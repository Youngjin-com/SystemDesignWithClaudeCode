package io.auction.i18n;

import io.auction.i18n.aggregate.MessageSource;
import io.auction.i18n.store.MessageSourceStore;
import org.springframework.context.support.AbstractMessageSource;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.Locale;

@Component
public class DatabaseMessageSource extends AbstractMessageSource {
    //
    private final MessageSourceStore messageSourceStore;

    public DatabaseMessageSource(MessageSourceStore messageSourceStore) {
        //
        this.messageSourceStore = messageSourceStore;
    }

    @Override
    protected MessageFormat resolveCode(String messageId, Locale locale) {
        //
        MessageSource messageSource = this.messageSourceStore.query(messageId, locale.toString());
        return new MessageFormat(messageSource.getMessage(), locale);
    }

}
