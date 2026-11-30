package io.auction.item.proxy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.auction.bid.aggregate.Lifecycle;
import io.auction.bid.aggregate.Policy;
import io.auction.context.RequestContext;
import io.auction.util.JsonUtil;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;


@Component
public class ItemWebClientProxy implements ItemProxy {
  //
  private final String host;

  public ItemWebClientProxy(@Value("${spring.proxy.service.item}") String host) {
    //
    this.host = host;
  }

  @Override
  public @NonNull Policy queryPolicy(String itemId) {
    //
    String token = RequestContext.request.get().getToken();

    String resultString = this.createWebClient(token).get()
            .uri("/" + itemId)
            .retrieve()
            .bodyToMono(String.class)
            .block();

    try {
        JsonNode resultNode = new ObjectMapper().readTree(resultString);
        // item.Policy를 bid.Policy 객체로 변환(Anti-Corruption Layer)한다.
        Policy result = JsonUtil.fromJson(resultNode.get("policy").toString(), Policy.class);
        result.setItemId(resultNode.get("itemId").asText());
        result.setLifecycle(Lifecycle.valueOf(resultNode.get("lifecycle").asText()));
        result.setCurrentPrice(resultNode.get("price").asInt());
        return result;
    } catch (JsonProcessingException e) {
        throw new RuntimeException(e);
    }
  }

  @Override
  public @NonNull Policy queryPolicyByKey(String itemKey) {
    //
    String token = itemKey.split(":")[0];
    String itemId = itemKey.split(":")[1];

    String resultString = this.createWebClient(token).get()
            .uri("/" + itemId)
            .retrieve()
            .bodyToMono(String.class)
            .block();

    try {
        JsonNode resultNode = new ObjectMapper().readTree(resultString);
        // item.Policy를 bid.Policy 객체로 변환(Anti-Corruption Layer)한다.
        Policy result = JsonUtil.fromJson(resultNode.get("policy").toString(), Policy.class);
        result.setItemId(resultNode.get("itemId").asText());
        result.setLifecycle(Lifecycle.valueOf(resultNode.get("lifecycle").asText()));
        result.setCurrentPrice(resultNode.get("price").asInt());
        return result;
    } catch (JsonProcessingException e) {
        throw new RuntimeException(e);
    }
  }

  private WebClient createWebClient(String token) {
    //
    return WebClient.builder()
            .baseUrl(host)
            .defaultHeader("Authorization", token)
            .defaultHeader("query", "QueryItem")
            .build();
  }

}
