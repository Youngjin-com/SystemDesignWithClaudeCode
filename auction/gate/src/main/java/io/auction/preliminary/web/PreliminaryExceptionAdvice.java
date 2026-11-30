package io.auction.preliminary.web;

import io.auction.i18n.DatabaseMessageSource;
import io.auction.preliminary.exception.InvalidSecretException;
import io.auction.preliminary.exception.SecretExpiredException;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Order(value = Ordered.LOWEST_PRECEDENCE - 2)
@RestControllerAdvice
public class PreliminaryExceptionAdvice extends ResponseEntityExceptionHandler {
    //
    private static final Logger logger = LoggerFactory.getLogger(PreliminaryExceptionAdvice.class);
    //
    private final DatabaseMessageSource messageSource;

    public PreliminaryExceptionAdvice(DatabaseMessageSource messageSource) {
        //
        this.messageSource = messageSource;
    }

    @ExceptionHandler(value = SecretExpiredException.class)
    public ResponseEntity<@NonNull Object> handleSecretExpiredException(SecretExpiredException exception,
                                                                        WebRequest webRequest) {
        //
        logger.debug("BidExceptionAdvisor.handle(SecretExpiredException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage("SecretExpiredException", null, LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = InvalidSecretException.class)
    public ResponseEntity<@NonNull Object> handleInvalidSecretException(InvalidSecretException exception,
                                                                        WebRequest webRequest) {
        //
        logger.debug("BidExceptionAdvisor.handle(InvalidSecretException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage("InvalidSecretException", null, LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

}
