package io.auction.inbox;

import io.auction.language.Identity;
import io.auction.message.AbstractedCommand;
import io.auction.message.AbstractedEvent;
import io.auction.language.IdName;
import io.auction.outbox.KafkaMessage;
import io.auction.util.JsonUtil;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.listener.AcknowledgingMessageListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.lang.Nullable;

import java.util.Iterator;

/**
 * https://hanseom.tistory.com/174
 */
public class KafkaStreamListener implements AcknowledgingMessageListener {
    //
    private Logger logger = LoggerFactory.getLogger(KafkaStreamListener.class);
    //
    private final InboxStore inboxStore;

    public KafkaStreamListener(InboxStore inboxStore) {
        //
        this.inboxStore = inboxStore;
    }

    @Override
    public void onMessage(Object receivedMessage) {
        //
    }

    @Override
    public void onMessage(ConsumerRecord consumerRecord, @Nullable Acknowledgment acknowledgment) {
        //
        logger.info("Stream received: " + consumerRecord.value());

        //
        Header identityHeader = this.findHeader(consumerRecord, "identity");
        KafkaMessage kafkaMessage = JsonUtil.fromJson(String.valueOf(consumerRecord.value()), KafkaMessage.class);

        try {
            Class<?> clazz = Class.forName(kafkaMessage.getTypeName());

            if (AbstractedEvent.class.isAssignableFrom(clazz)) {
                Class<AbstractedEvent> eventClazz = (Class<AbstractedEvent>) Class.forName(kafkaMessage.getTypeName());
                AbstractedEvent event = JsonUtil.fromJson(kafkaMessage.getPayload(), eventClazz);
                event.identity(JsonUtil.fromJson(new String(identityHeader.value()), Identity.class));
                this.inboxStore.create(event);
            } else {
                Class<AbstractedCommand> commandClazz = (Class<AbstractedCommand>) Class.forName(kafkaMessage.getTypeName());
                AbstractedCommand command = JsonUtil.fromJson(kafkaMessage.getPayload(), commandClazz);
                command.messageId(kafkaMessage.getMessageId());
                command.time(kafkaMessage.getTime());
                this.inboxStore.create(command);
            }

            acknowledgment.acknowledge();
        } catch (ClassNotFoundException e) {
            logger.warn(String.format("could not find %s class", kafkaMessage.getTypeName()));
        }
    }

    private Header findHeader(ConsumerRecord<String, String> consumerRecord, String key) {
        //
        Header result = null;
        Iterator<Header> headers = consumerRecord.headers().headers(key).iterator();
        while (headers.hasNext()) {
            Header header = headers.next();
            if (key.equals(header.key())) {
                result = header;
                break;
            }
        }
        return result;
    }

//    @Override
//    public void onMessage(Object receivedMessage, @Nullable Acknowledgment acknowledgment) {
//        //
//        ConsumerRecord consumerRecord = (ConsumerRecord)receivedMessage;
//        logger.info("Stream received: " + consumerRecord.value());
//
//        //
//        Header workspaceHeader = this.findHeader(consumerRecord, "workspace");
//        Header identityHeader = this.findHeader(consumerRecord, "identity");
//        KafkaMessage kafkaMessage = JsonUtil.fromJson(String.valueOf(consumerRecord.value()), KafkaMessage.class);
//
//        try {
//            Class<?> clazz = Class.forName(kafkaMessage.getTypeName());
//
//            if (AbstractedEvent.class.isAssignableFrom(clazz)) {
//                Class<AbstractedEvent> eventClazz = (Class<AbstractedEvent>) Class.forName(kafkaMessage.getTypeName());
//                AbstractedEvent event = JsonUtil.fromJson(kafkaMessage.getPayload(), eventClazz);
//                event.identity(JsonUtil.fromJson(new String(identityHeader.value()), Identity.class));
//                event.workspace(JsonUtil.fromJson(new String(workspaceHeader.value()), CurrentWorkspace.class));
//                this.inboxStore.create(event);
//            } else {
//                Class<AbstractedCommand> commandClazz = (Class<AbstractedCommand>) Class.forName(kafkaMessage.getTypeName());
//                AbstractedCommand command = JsonUtil.fromJson(kafkaMessage.getPayload(), commandClazz);
//                command.messageId(kafkaMessage.getMessageId());
//                command.time(kafkaMessage.getTime());
//                command.workspace(JsonUtil.fromJson(new String(workspaceHeader.value()), CurrentWorkspace.class));
//                this.inboxStore.create(command);
//            }
//
//            acknowledgment.acknowledge();
//        } catch (ClassNotFoundException e) {
//            logger.warn(String.format("could not find %s class", kafkaMessage.getTypeName()));
//        }
//    }

}
