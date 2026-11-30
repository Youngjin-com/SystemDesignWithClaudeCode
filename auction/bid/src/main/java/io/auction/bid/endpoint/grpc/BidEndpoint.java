package io.auction.bid.endpoint.grpc;

import com.google.protobuf.Empty;
import io.auction.bid.command.BidToItem;
import io.auction.bid.service.BidService;
import io.auction.configuration.grpc.GrpcInterceptor;
import io.auction.endpoint.grpc.BidGrpc;
import io.auction.language.Identity;
import io.auction.configuration.security.jwt.token.Token;
import io.auction.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

@Service(value = "bidGrpcEndpoint")
public class BidEndpoint extends BidGrpc.BidImplBase {
  //
  private static final Logger logger = LoggerFactory.getLogger(BidEndpoint.class);
  //
  private final BidService bidService;
  //
  private final RedisTemplate<String, String> redisTemplate;

  public BidEndpoint(BidService bidService,
                     RedisTemplate redisTemplate) {
      //
      this.bidService = bidService;
      this.redisTemplate = redisTemplate;
  }

  @Override
  public void bidToItem(io.auction.endpoint.grpc.BidProto.BidToItem request,
                        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
    //
    String id = GrpcInterceptor.IDENTITY_KEY.get();

    ValueOperations<String, String> ValueOperations = this.redisTemplate.opsForValue();
    String identityJson = ValueOperations.get(Token.TOKEN_ACCESS + id);
    Identity identity = JsonUtil.fromJson(identityJson, Identity.class);

    BidToItem command = new BidToItem(request.getItemId(), request.getBidPrice());
    command.identity(identity);
    this.bidService.bidToItem(command);

    responseObserver.onNext(Empty.getDefaultInstance());
    responseObserver.onCompleted();
  }

}
