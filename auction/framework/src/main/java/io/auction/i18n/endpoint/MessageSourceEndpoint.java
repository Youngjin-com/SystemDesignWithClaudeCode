package io.auction.i18n.endpoint;

import io.auction.i18n.service.MessageSourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/i18n/**")
public class MessageSourceEndpoint {
    //
    private static final Logger logger = LoggerFactory.getLogger(MessageSourceEndpoint.class);
    //
    private final MessageSourceService messageSourceService;

    public MessageSourceEndpoint(MessageSourceService messageSourceService) {
        //
        this.messageSourceService = messageSourceService;
    }

}
