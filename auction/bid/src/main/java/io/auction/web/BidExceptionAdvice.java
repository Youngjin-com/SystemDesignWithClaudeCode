package io.auction.web;

import io.auction.bid.exception.*;
import io.auction.i18n.DatabaseMessageSource;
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
public class BidExceptionAdvice extends ResponseEntityExceptionHandler {
    //
    private static final Logger logger = LoggerFactory.getLogger(BidExceptionAdvice.class);
    //
    private final DatabaseMessageSource messageSource;

    public BidExceptionAdvice(DatabaseMessageSource messageSource) {
        //
        this.messageSource = messageSource;
    }

    @ExceptionHandler(value = BiddingPriceException.class)
    public ResponseEntity<@NonNull Object> handleBidingPriceException(BiddingPriceException exception,
                                                                      WebRequest webRequest) {
        //
        logger.debug("BidExceptionAdvisor.handle(BidingPriceException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage("BidingPriceException", null, LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = IncrementalPriceException.class)
    public ResponseEntity<@NonNull Object> handleIncrementalPriceException(IncrementalPriceException exception,
                                                                  WebRequest webRequest) {
        //
        logger.debug("BidExceptionAdvisor.handle(IncrementalPriceException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage(exception.getClass().getSimpleName(),
                new Object[] { exception.getIncrementalPrice() },
                LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = NotBiddingTimeException.class)
    public ResponseEntity<@NonNull Object> handleNotBiddingTimeException(NotBiddingTimeException exception,
                                                                WebRequest webRequest) {
        //
        logger.debug("BidExceptionAdvisor.handle(NotBiddingTimeException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage("NotBiddingTimeException", null, LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(value = NotOpenException.class)
    public ResponseEntity<@NonNull Object> handleNotOpenException(NotOpenException exception,
                                                         WebRequest webRequest) {
        //
        logger.debug("BidExceptionAdvisor.handle(NotOpenException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage("NotOpenException", null, LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(value = NotLatestBidException.class)
    public ResponseEntity<@NonNull Object> handleNotLatestBidException(NotLatestBidException exception,
                                                              WebRequest webRequest) {
        //
        logger.debug("BidExceptionAdvisor.handle(NotLatestBidException)");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", exception.getClass().getSimpleName());
        body.put("message", messageSource.getMessage("NotLatestBidException", null, LocaleContextHolder.getLocale()));
        body.put("path", webRequest.getContextPath());
        body.put("control", "");

        logger.error("", exception);

        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

}
