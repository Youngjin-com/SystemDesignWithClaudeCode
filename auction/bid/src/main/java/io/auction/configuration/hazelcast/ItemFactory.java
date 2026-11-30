package io.auction.configuration.hazelcast;

import com.hazelcast.map.MapLoader;
import com.hazelcast.map.MapStoreFactory;
import io.auction.bid.aggregate.Policy;
import io.auction.item.proxy.ItemProxy;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;

@Component
public class ItemFactory implements MapStoreFactory<String, Policy> {
  //
  private final ApplicationContext applicationContext;

  public ItemFactory(ApplicationContext applicationContext) {
    //
    this.applicationContext = applicationContext;
  }

  @Override
  public MapLoader<String, Policy> newMapStore(String s, Properties properties) {
    //
    return applicationContext.getBean(ItemLoader.class);
  }

  @Component
  public static class ItemLoader implements MapLoader<String, Policy> {
    //
    private final ItemProxy itemProxy;

    public ItemLoader(ItemProxy itemProxy) {
      //
      this.itemProxy = itemProxy;
    }

    @Override
    public Policy load(String itemKey) {
      //
      return this.itemProxy.queryPolicyByKey(itemKey);
    }

    @Override
    public Map<String, Policy> loadAll(Collection<String> collection) {
      //
      return Map.of();
    }

    @Override
    public Iterable<String> loadAllKeys() {
      //
      return Collections.emptyList();
    }
  }

}
