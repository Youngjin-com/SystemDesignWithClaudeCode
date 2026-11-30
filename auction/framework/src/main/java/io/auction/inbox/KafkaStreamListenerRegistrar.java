package io.auction.inbox;

import jakarta.annotation.PostConstruct;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class KafkaStreamListenerRegistrar implements BeanFactoryAware {
    //
    private static final Logger logger = LoggerFactory.getLogger(KafkaStreamListenerRegistrar.class);
    //
    private BeanFactory beanFactory;
    //
    private final String serviceName;
    private final String bootstrapServers;
    private final String[] topics;
    //
    private final InboxStore inboxStore;

    public KafkaStreamListenerRegistrar(@Value("${spring.application.name}") String serviceName,
                                        @Value("${spring.kafka.consumer.bootstrap-servers}") String bootstrapServers,
                                        @Value("${spring.kafka.consumer.topics:}") String[] topics,
                                        InboxStore inboxStore) {
        //
        this.serviceName = serviceName;
        this.bootstrapServers = bootstrapServers;
        this.topics = topics;
        //
        this.inboxStore = inboxStore;
    }

    @PostConstruct
    public void initialize() {
        //
    }

    @EventListener(ApplicationReadyEvent.class)
    public void on() {
        //
        if (topics == null) {
            return;
        }

        for (String topic: topics) {
            //
            KafkaMessageListenerContainer listener = streamMessageListenerContainer(topic);
            listener.start();
            ConfigurableBeanFactory configurableBeanFactory = (ConfigurableBeanFactory) beanFactory;
            configurableBeanFactory.registerSingleton(topic + "StreamListener", listener);
            logger.debug(String.format("%sStreamListener", topic));
        }
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        //
        this.beanFactory = beanFactory;
    }

    private KafkaMessageListenerContainer<String, String> streamMessageListenerContainer(String topic) {
        //
        ContainerProperties containerProperties = new ContainerProperties(topic);
        containerProperties.setMessageListener(new KafkaStreamListener(inboxStore));

        ConsumerFactory<String, String> consumerFactory = new DefaultKafkaConsumerFactory<>(consumerProperties());
        KafkaMessageListenerContainer<String, String> listenerContainer = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
        listenerContainer.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
        listenerContainer.setAutoStartup(false);
        listenerContainer.setBeanName(topic + "StreamListener");

        return listenerContainer;
    }

    private Map<String, Object> consumerProperties(){

        //
        logger.info("kafka boostrap-servers: " + this.bootstrapServers);

        Map<String, Object> properties = new HashMap<>();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, this.bootstrapServers);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, this.serviceName);
        // deserialization
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        // manual commit
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        // not read to uncommitted message
        properties.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");

        return properties;
    }

}
