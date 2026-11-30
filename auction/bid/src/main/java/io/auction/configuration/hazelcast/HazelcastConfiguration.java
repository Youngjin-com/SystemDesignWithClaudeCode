package io.auction.configuration.hazelcast;

import com.hazelcast.config.Config;
import com.hazelcast.config.MapConfig;
import com.hazelcast.config.MapStoreConfig;
import com.hazelcast.config.NetworkConfig;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HazelcastConfiguration {

  @Bean
  public HazelcastInstance hazelcastInstance(ItemFactory itemFactory) {
    //
    Config config = new Config();
    config.setClusterName("spring-hazelcast-cluster-from-java");

    NetworkConfig networkConfig = config.getNetworkConfig();
    networkConfig.getInterfaces().addInterface("127.0.0.1");

    HazelcastInstance hazelcastInstance = Hazelcast.newHazelcastInstance(config);

    // add policies
    MapConfig policies = config.getMapConfig("policies");
    policies.setMaxIdleSeconds(30);
    MapStoreConfig policyMapStoreConfig = new MapStoreConfig();
    policyMapStoreConfig.setInitialLoadMode(MapStoreConfig.InitialLoadMode.LAZY);
    policyMapStoreConfig.setFactoryImplementation(itemFactory);
    policies.setMapStoreConfig(policyMapStoreConfig);

    return hazelcastInstance;
  }

}
