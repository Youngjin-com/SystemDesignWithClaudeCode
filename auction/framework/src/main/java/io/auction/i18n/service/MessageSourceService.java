package io.auction.i18n.service;

import io.auction.i18n.aggregate.MessageSource;
import io.auction.i18n.command.ChangeMessageSource;
import io.auction.i18n.command.CreateMessageSource;
import io.auction.i18n.command.DeleteMessageSource;
import io.auction.i18n.exception.MessageSourceAlreadyExistsException;
import io.auction.i18n.query.QueryMessageSource;
import io.auction.i18n.store.MessageSourceStore;
import org.springframework.stereotype.Service;

@Service
public class MessageSourceService {
    //
    private final MessageSourceStore messageSourceStore;

    public MessageSourceService(MessageSourceStore messageSourceStore) {
        //
        this.messageSourceStore = messageSourceStore;
    }

    public void createMessageSource(CreateMessageSource command) {
        //
        boolean exists = this.messageSourceStore.exists(command.getMessageId(), command.getLocale());
        if (exists) {
            throw new MessageSourceAlreadyExistsException(command.getMessageId());
        }

        MessageSource messageSource = new MessageSource(command);
        this.messageSourceStore.create(messageSource);
    }

    public MessageSource queryMessageSource(QueryMessageSource query) {
        //
        return this.messageSourceStore.query(query.getMessageId(), query.getLocale());
    }

    public void changeMessageSource(ChangeMessageSource command) {
        //
        MessageSource messageSource = this.messageSourceStore.query(command.getMessageId(), command.getLocale());
        messageSource.changeMessageSource(command);
        this.messageSourceStore.update(messageSource);
    }

    public void deleteMessageSource(DeleteMessageSource command) {
        //
        this.messageSourceStore.delete(command.getMessageId(), command.getLocale());
    }
}
