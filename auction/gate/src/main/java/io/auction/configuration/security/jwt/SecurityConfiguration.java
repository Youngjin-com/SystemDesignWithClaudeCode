package io.auction.configuration.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.auction.configuration.security.jwt.token.Token;
import io.auction.configuration.security.jwt.token.TokenProvider;
import io.auction.language.Identity;
import io.auction.passport.command.SignOut;
import io.auction.passport.service.AuthenticationService;
import io.auction.security.HeaderRequestMatcher;
import io.auction.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.*;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    //
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfiguration.class);
    //
    private final TokenProvider tokenProvider;
    private final AuthenticateProvider authenticateProvider;
    private final AuthenticationService authenticationService;
    private final RedisTemplate<String, String> redisTemplate;

    public SecurityConfiguration(TokenProvider tokenProvider,
                                 AuthenticateProvider authenticateProvider,
                                 AuthenticationService authenticationService,
                                 RedisTemplate<String, String> redisTemplate) {
        //
        this.tokenProvider = tokenProvider;
        this.authenticateProvider = authenticateProvider;
        this.authenticationService = authenticationService;
        this.redisTemplate = redisTemplate;
    }

    @Bean
    public WebSecurityCustomizer configure() {
        return web -> web.ignoring().requestMatchers(
            PathPatternRequestMatcher.withDefaults().matcher("/actuator/**"),
            new HeaderRequestMatcher());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        //
        return httpSecurity.csrf(new Customizer<CsrfConfigurer<HttpSecurity>>() {
                @Override
                public void customize(CsrfConfigurer<HttpSecurity> httpSecurityCsrfConfigurer) {
                    httpSecurityCsrfConfigurer.disable();
                }
            }).cors(new Customizer<CorsConfigurer<HttpSecurity>>() {
                @Override
                public void customize(CorsConfigurer<HttpSecurity> httpSecurityCorsConfigurer) {
                    httpSecurityCorsConfigurer.disable();
                }
            }).authenticationProvider(this.authenticateProvider)
            .sessionManagement(new Customizer<SessionManagementConfigurer<HttpSecurity>>() {
                @Override
                public void customize(SessionManagementConfigurer<HttpSecurity> httpSecuritySessionManagementConfigurer) {
                    httpSecuritySessionManagementConfigurer.sessionCreationPolicy(SessionCreationPolicy.NEVER);
                }
            })
            .formLogin(new Customizer<FormLoginConfigurer<HttpSecurity>>() {
                @Override
                public void customize(FormLoginConfigurer<HttpSecurity> httpSecurityFormLoginConfigurer) {
                    httpSecurityFormLoginConfigurer.loginProcessingUrl("/signin");
                    httpSecurityFormLoginConfigurer.permitAll();
                    httpSecurityFormLoginConfigurer.usernameParameter("email");
                    httpSecurityFormLoginConfigurer.passwordParameter("password");
                    httpSecurityFormLoginConfigurer.successHandler(new AuthenticationSuccessHandler() {
                        @Override
                        public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
                            //
                            Identity identity = (Identity) authentication.getPrincipal();
                            Token token = tokenProvider.createToken(identity);

                            ValueOperations<String, String> valueOperations = redisTemplate.opsForValue();
                            valueOperations.set(Token.TOKEN_ACCESS + identity.id(), JsonUtil.toJson(identity), TokenProvider.tokenTime, TimeUnit.MILLISECONDS);
                            valueOperations.set(Token.TOKEN_REFRESH + identity.id(), token.getRefresh(), TokenProvider.refreshTime, TimeUnit.MILLISECONDS);

                            response.getWriter().write(JsonUtil.toJson(token));
                        }
                    });
                    httpSecurityFormLoginConfigurer.failureHandler(new AuthenticationFailureHandler() {
                        @Override
                        public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
                            //
                            Map<String, Object> body = new HashMap();
                            body.put("timestamp", LocalDateTime.now().toString());
                            body.put("status", HttpStatus.UNAUTHORIZED.value());
                            body.put("error", exception.getClass().getSimpleName());
                            body.put("message", exception.getMessage());
                            body.put("path", request.getContextPath());

                            logger.error("", exception);

                            ObjectMapper mapper = new ObjectMapper();

                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.getWriter().write(mapper.writeValueAsString(body));
                            response.getWriter().flush();
                        }
                    });
                }
            }).addFilterBefore(
                new TokenAuthenticationFilter(this.tokenProvider), UsernamePasswordAuthenticationFilter.class
            ).addFilterBefore(
                new TokenExceptionFilter(), TokenAuthenticationFilter.class
).logout(new Customizer<LogoutConfigurer<HttpSecurity>>() {
    @Override
    public void customize(LogoutConfigurer<HttpSecurity> httpSecurityLogoutConfigurer) {
        httpSecurityLogoutConfigurer.logoutUrl("/signout")
            .clearAuthentication(false)
            .addLogoutHandler(new LogoutHandler() {
                @Override
                public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
                    //
                    HttpServletRequest httpServletRequest = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
                    String authorizationHeader = httpServletRequest.getHeader("Authorization");
                    if (authorizationHeader == null) {
                        return;
                    }

                    String token = authorizationHeader.replace("Bearer ", "");
                    tokenProvider.validateToken(token);
                    Identity identity = tokenProvider.getIdentity(token);

                    if (!redisTemplate.hasKey(Token.TOKEN_ACCESS + identity.id())) {
                        return;
                    }

                    SignOut command = new SignOut(identity.id());
                    authenticationService.signOut(command);

                    redisTemplate.delete(Token.TOKEN_ACCESS + identity.id());
                    redisTemplate.delete(Token.TOKEN_REFRESH + identity.id());
                    SecurityContextHolder.clearContext();
                }
            })
            .logoutSuccessHandler(new LogoutSuccessHandler() {
                @Override
                public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
                    //
                }
            });
    }
}).authorizeHttpRequests(new Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry>() {
                @Override
                public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry authorizationManagerRequestMatcherRegistry) {
                    authorizationManagerRequestMatcherRegistry
                        .requestMatchers("/signin*", "/refresh*").permitAll()
                        .anyRequest().authenticated();
                }
            }).exceptionHandling(new Customizer<ExceptionHandlingConfigurer<HttpSecurity>>() {
                @Override
                public void customize(ExceptionHandlingConfigurer<HttpSecurity> httpSecurityExceptionHandlingConfigurer) {
                    httpSecurityExceptionHandlingConfigurer.authenticationEntryPoint(new Http401AuthenticationEntryPoint());
                }
            }).build();
    }

}
