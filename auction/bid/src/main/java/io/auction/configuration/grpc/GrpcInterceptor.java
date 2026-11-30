package io.auction.configuration.grpc;

import io.auction.context.Request;
import io.auction.context.RequestContext;
import io.auction.language.Identity;
import io.auction.configuration.security.jwt.token.Token;
import io.auction.configuration.security.jwt.token.TokenProvider;
import io.grpc.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.InsufficientAuthenticationException;


public class GrpcInterceptor implements ServerInterceptor {
    //
    public static final Context.Key<String> IDENTITY_KEY = Context.key("identity"); // Example key
    //
    private static final Logger logger = LoggerFactory.getLogger(GrpcInterceptor.class);
    //
    private final RedisTemplate<String, String> redisTemplate;
    private final TokenProvider tokenProvider;

    public GrpcInterceptor(RedisTemplate<String, String> redisTemplate,
                           TokenProvider tokenProvider) {
        //
        this.redisTemplate = redisTemplate;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(ServerCall<ReqT, RespT> call,
                                                                 Metadata headers,
                                                                 ServerCallHandler<ReqT, RespT> next) {
        // listing headers
        headers.keys().forEach(key -> {
           logger.info("Header - {}: {}", key, headers.get(Metadata.Key.of(key,  Metadata.ASCII_STRING_MARSHALLER)));
        });

        // check token
        String token = headers.get(Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER)).replace("Bearer ", "");
        Identity identity = this.tokenProvider.getIdentity(token);
        if (!this.redisTemplate.hasKey(Token.TOKEN_ACCESS + identity.id())) {
            throw new InsufficientAuthenticationException("Identity is not found.");
        }
        Context context = Context.current().withValue(IDENTITY_KEY, identity.id());

        // create context
        Request request = new Request();
        request.setToken(token);
        request.setIdentity(identity);
        RequestContext.request.set(request);

        // 원래 호출 계속 진행
        ServerCall.Listener<ReqT> listener = Contexts.interceptCall(context, call, headers, next);

        // 응답 로깅
        return new ForwardingServerCallListener.SimpleForwardingServerCallListener<ReqT>(listener) {
            @Override
            public void onComplete() {
                logMessage("Call completed", call.getMethodDescriptor().getFullMethodName());
                super.onComplete();
            }

            @Override
            public void onCancel() {
                logMessage("Call cancelled", call.getMethodDescriptor().getFullMethodName());
                super.onCancel();
            }

            @Override
            public void onMessage(ReqT message) {
                logMessage("Received message", message.toString());
                super.onMessage(message);
            }
        };
    }

    private void logMessage(String title, String message) {
        //
        logger.info("{} [{}]", title, message);
    }
}
