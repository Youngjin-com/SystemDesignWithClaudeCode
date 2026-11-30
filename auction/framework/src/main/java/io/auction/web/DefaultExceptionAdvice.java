package io.auction.web;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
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

@Order(value = Ordered.LOWEST_PRECEDENCE - 1)
@RestControllerAdvice
public class DefaultExceptionAdvice extends ResponseEntityExceptionHandler {
    //
    private static final Logger logger = LoggerFactory.getLogger(DefaultExceptionAdvice.class);
    //
    private final MessageSource messageSource;

    public DefaultExceptionAdvice(MessageSource messageSource) {
        //
        this.messageSource = messageSource;
    }

    /**
     * 알 수 없는 예외를 500 응답 코드로 반환한다.
     * @param exception
     * @param webRequest
     * @return
     */
    @ExceptionHandler(value = RuntimeException.class)
    public ResponseEntity<@NonNull Object> handleRuntimeException(RuntimeException exception,
                                                                  WebRequest webRequest) {
        //
        logger.debug("DefaultExceptionAdvisor.handle(RuntimeException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage("RuntimeException", null, LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * 처리할 수 없는 상태를 500 응답 코드로 반환한다.
     * @param exception
     * @param webRequest
     * @return
     */
    @ExceptionHandler(value = IllegalStateException.class)
    public ResponseEntity<@NonNull Object> handleIllegalStateException(IllegalStateException exception,
                                                                       WebRequest webRequest) {
        //
        logger.debug("DefaultExceptionAdvisor.handle(IllegalStateException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage("IllegalStateException", null, LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }
}
