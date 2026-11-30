package io.auction.configuration.security.jwt;

import io.auction.configuration.security.jwt.token.Token;
import io.auction.configuration.security.jwt.token.TokenProvider;
import io.auction.context.Request;
import io.auction.context.RequestContext;
import io.auction.language.Identity;
import io.auction.message.AbstractedCommand;
import io.auction.message.AbstractedQuery;
import io.auction.security.EndpointAuthorize;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.Optional;

@Aspect
@Component
public class EndpointAuthorizeAspect {
    //
    private static final Logger logger = LoggerFactory.getLogger(EndpointAuthorizeAspect.class);
    //
    @Value("${spring.application.name}")
    private String serviceName;
    //
    private final TokenProvider tokenProvider;
    private final RedisTemplate<String, String> redisTemplate;

    public EndpointAuthorizeAspect(TokenProvider tokenProvider,
                                   RedisTemplate<String, String> redisTemplate) {
        //
        this.tokenProvider = tokenProvider;
        this.redisTemplate = redisTemplate;
    }

    @Pointcut("@annotation(org.springframework.web.bind.annotation.RestController)")
    public void endpointPointcut() {}

    @Pointcut("execution(* *..*HttpEndpoint.*(..))")
    public void operationPointcut() {}

    @Around("operationPointcut()")
    public Object around(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        //
        HttpServletRequest httpServletRequest = ((ServletRequestAttributes)RequestContextHolder.getRequestAttributes()).getRequest();
        logger.info(String.format("HttpServletRequest.requestURI: %s", httpServletRequest.getRequestURI()));

        MethodSignature methodSignature = (MethodSignature) proceedingJoinPoint.getSignature();
        EndpointAuthorize endpointAuthorize = methodSignature.getMethod().getAnnotation(EndpointAuthorize.class);

        if (endpointAuthorize == null) {
            throw new IllegalStateException("@EndpointAuthorize is not annotated.");
        }

        if (endpointAuthorize.anonymous() && !this.tokenProvider.hasToken(httpServletRequest)) {
            return proceedingJoinPoint.proceed();
        }

        // check token
        Identity identity = this.tokenProvider.getIdentity(httpServletRequest);
        if (!this.redisTemplate.hasKey(Token.TOKEN_ACCESS + identity.id())) {
            throw new InsufficientAuthenticationException("Passport is not found.");
        }

        if ("/refresh".equals(httpServletRequest.getRequestURI())) {
            String token = this.tokenProvider.resolveToken(httpServletRequest);
            this.tokenProvider.validateToken(token);
            Authentication authentication = this.tokenProvider.getAuthentication(token);
            if (!this.redisTemplate.hasKey(Token.TOKEN_REFRESH + identity.id())) {
                throw new AuthenticationServiceException("Refresh token is not found.");
            }
            if (!token.equals(this.redisTemplate.opsForValue().get(Token.TOKEN_REFRESH + identity.id()))) {
                throw new AuthenticationServiceException("Refresh token is not valid.");
            }
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        Request request = new Request();
        request.setIdentity(identity);
        RequestContext.request.set(request);

        Optional<Object> command = Arrays.stream(proceedingJoinPoint.getArgs()).filter(item -> AbstractedCommand.class.isAssignableFrom(item.getClass())).findFirst();
        Optional<Object> query = Arrays.stream(proceedingJoinPoint.getArgs()).filter(item -> AbstractedQuery.class.isAssignableFrom(item.getClass())).findFirst();
        command.ifPresent(o -> ((AbstractedCommand) o).identity(identity));
        query.ifPresent(o -> ((AbstractedQuery) o).identity(identity));

        //
        if (endpointAuthorize.anonymous()) {
            return proceedingJoinPoint.proceed();
        }

        return proceedingJoinPoint.proceed();
    }

}
