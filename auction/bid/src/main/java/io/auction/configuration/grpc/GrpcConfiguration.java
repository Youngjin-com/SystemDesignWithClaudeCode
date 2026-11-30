package io.auction.configuration.grpc;

import io.auction.configuration.security.jwt.token.TokenProvider;
import io.grpc.ServerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.grpc.server.security.GrpcSecurity;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class GrpcConfiguration {
    //
    private final RedisTemplate<String, String> redisTemplate;
    private final TokenProvider tokenProvider;

    public GrpcConfiguration(RedisTemplate<String, String> redisTemplate,
                             TokenProvider tokenProvider) {
        //
        this.redisTemplate = redisTemplate;
        this.tokenProvider = tokenProvider;
    }

    @Bean
    @GlobalServerInterceptor
    public ServerInterceptor grpcServerInterceptor() {
        //
        return new GrpcInterceptor(this.redisTemplate, this.tokenProvider);
    }

    @Bean
    @GlobalServerInterceptor
    public ServerInterceptor securityInterceptor(GrpcSecurity security) throws Exception {
        return security.authorizeRequests(requests -> requests.methods("*")
//                .hasAuthority("ROLE_ADMIN")
//                .methods("Simple/SayHello")
//                .hasAuthority("ROLE_USER")
//                .methods("grpc.*/*")
                .permitAll())
//                .allRequests()
//                .denyAll())
            .httpBasic(withDefaults())
//            .preauth(withDefaults())
            .build();

    }
}
