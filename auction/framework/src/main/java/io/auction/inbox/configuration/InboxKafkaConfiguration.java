//package io.auction.inbox.configuration;
//
//import org.apache.kafka.clients.consumer.ConsumerConfig;
//import org.apache.kafka.common.serialization.StringSerializer;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.kafka.core.ConsumerFactory;
//import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Configuration
//public class InboxKafkaConfiguration {
//    //
//    private static final Logger logger = LoggerFactory.getLogger(InboxKafkaConfiguration.class);
//    //
//    private final String bootstrapServers;
//
//    public InboxKafkaConfiguration(@Value("${spring.kafka.producer.bootstrap-servers}") String bootstrapServers) {
//        //
//        this.bootstrapServers = bootstrapServers;
//    }
//
//    @Bean
//    public ConsumerFactory<String, Object> consumerFactory() {
//        //
//        logger.info("kafka boostrap-servers: " + this.bootstrapServers);
//
//        Map<String, Object> configProps = new HashMap<>();
//        configProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, this.bootstrapServers);
//        configProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
//        configProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
//        configProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
//        return new DefaultKafkaConsumerFactory<>(configProps);
//    }
//}
