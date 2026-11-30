package io.auction.outbox;

import io.auction.context.Request;
import io.auction.context.RequestContext;
import io.auction.language.Identity;
import io.auction.message.AbstractedEvent;
import io.auction.lock.lock.Lock;
import io.auction.messaging.Event;
import io.auction.outbox.jpa.OutboxJpo;
import io.auction.outbox.util.PartitionUtil;
import io.auction.util.JsonUtil;
import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxRelay {
  //
  private static final Logger logger = LoggerFactory.getLogger(OutboxRelay.class);
  //
  private final String serviceName;
  //
  private final OutboxStore outboxStore;
  //
  private final KafkaTemplate<String, String> kafkaTemplate;
  //
  private final Lock lock;

  public OutboxRelay(@Value("${spring.application.name}") String serviceName,
                     OutboxStore outboxStore,
                     ProducerFactory<String, String> producerFactory,
                     Lock lock) {
      //
      this.serviceName = serviceName;
      //
      this.outboxStore = outboxStore;
      //
      this.kafkaTemplate = new KafkaTemplate<String, String>(producerFactory);
      //
      this.lock = lock;
  }

  @Scheduled(fixedDelay = 500L)
  @Transactional
  @Retryable(maxAttempts = 2, retryFor = { OptimisticLockException.class })
  public void relay() {
    //
    String lockName = "space:" + serviceName + ":locks:outbox";
    boolean lockAcquired = lock.acquireLock(lockName, 1, 10, TimeUnit.SECONDS);
    if (!lockAcquired) {
        return;
    }

    List<OutboxJpo> jpos = this.outboxStore.queryRelayingMessages();

    for (OutboxJpo jpo : jpos) {
      //
      try {
        Class<?> clazz = Class.forName(jpo.getTypeName());

        if (AbstractedEvent.class.isAssignableFrom(clazz)) {
          Identity identity = JsonUtil.fromJson(jpo.getIdentity(), Identity.class);
          Request request = new Request();
          request.setIdentity(identity);
          RequestContext.request.set(request);

          AbstractedEvent event = (AbstractedEvent) JsonUtil.fromJson(jpo.getPayload(), clazz);

          event.messageId(jpo.getMessageId());
          event.time(jpo.getTime());

          KafkaMessage kafkaMessage = new KafkaMessage(event.messageId(),
              event.getClass().getTypeName(), JsonUtil.toJson(event),
              event.time());

          String topicName = this.serviceName;
          int partition = 0;

          Event annotation = event.getClass().getAnnotation(Event.class);
          if (annotation != null) {
            topicName = !"".equals(annotation.topic()) ? annotation.topic() : topicName;
            if (annotation.partitionSize() > 1) {
              partition = PartitionUtil.toIndex(event.identifier(), annotation.partitionSize());
            }
          }

          // KafkaHeaders.PARTITION와 KafkaHeaders.KEY를 선택적으로 사용합니다.
          Message<String> message = MessageBuilder.withPayload(JsonUtil.toJson(kafkaMessage))
              .setHeader(KafkaHeaders.TOPIC, topicName)
              .setHeader(KafkaHeaders.PARTITION, partition)
              //.setHeader(KafkaHeaders.KEY, event.identifier())
              .setHeader("identity", jpo.getIdentity())
              .setHeader("messageId", jpo.getMessageId())
              .build();

          this.kafkaTemplate.send(message);
        }

        jpo.setRelayed(true);
        this.outboxStore.update(jpo);
      } catch (ClassNotFoundException e) {
          throw new RuntimeException(e);
      }
    }

    this.lock.releaseLock(lockName);
  }
}
