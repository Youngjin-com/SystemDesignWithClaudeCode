package io.auction.configuration.security;

import io.auction.security.HeaderRequestMatcher;
import io.auction.security.Http401AuthenticationEntryPoint;
import io.auction.configuration.security.jwt.TokenAuthenticationFilter;
import io.auction.configuration.security.jwt.TokenExceptionFilter;
import io.auction.configuration.security.jwt.token.TokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.*;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
  //
  private final TokenProvider tokenProvider;
  private final String[] ignoring;

  public SecurityConfiguration(TokenProvider tokenProvider,
                               @Value("${spring.security.ignoring:}") String[] ignoring) {
    //
    this.tokenProvider = tokenProvider;
    this.ignoring = ignoring;
  }

  @Bean
  public WebSecurityCustomizer configure() {
    //
    List<RequestMatcher> matchers = new ArrayList<>();
    matchers.add(PathPatternRequestMatcher.withDefaults().matcher("/actuator/**"));
    matchers.addAll(Arrays.stream(ignoring)
            .map(uri -> {return PathPatternRequestMatcher.withDefaults().matcher(uri);})
            .toList());
    matchers.add(new HeaderRequestMatcher());

    return web -> web.ignoring().requestMatchers(matchers.toArray(new RequestMatcher[0]));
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
    }).addFilterBefore(
            new TokenAuthenticationFilter(this.tokenProvider), UsernamePasswordAuthenticationFilter.class
    ).addFilterBefore(
            new TokenExceptionFilter(), TokenAuthenticationFilter.class
    ).sessionManagement(new Customizer<SessionManagementConfigurer<HttpSecurity>>() {
        @Override
        public void customize(SessionManagementConfigurer<HttpSecurity> httpSecuritySessionManagementConfigurer) {
            httpSecuritySessionManagementConfigurer.sessionCreationPolicy(SessionCreationPolicy.NEVER);
        }
    }).authorizeHttpRequests(new Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry>() {
        @Override
        public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry authorizationManagerRequestMatcherRegistry) {
            authorizationManagerRequestMatcherRegistry
                    //.requestMatchers("/signin*", "/refresh*").permitAll()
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
