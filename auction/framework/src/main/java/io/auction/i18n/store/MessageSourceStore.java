package io.auction.i18n.store;

import io.auction.i18n.aggregate.MessageSource;
import io.auction.i18n.store.jpa.MessageSourceJpo;
import io.auction.i18n.store.jpa.MessageSourceRepository;
import org.springframework.stereotype.Repository;

@Repository
public class MessageSourceStore {
    //
    private final MessageSourceRepository messageSourceRepository;

    public MessageSourceStore(MessageSourceRepository messageSourceRepository) {
        //
        this.messageSourceRepository = messageSourceRepository;
    }

    public void create(MessageSource messageSource) {
        //
        this.messageSourceRepository.save(new MessageSourceJpo(messageSource));
    }

    public MessageSource query(String messageId, String locale) {
        //
        MessageSourceJpo jpo = this.messageSourceRepository.queryByMessageIdAndLocale(messageId, locale);
        if (jpo != null) {
            return jpo.toI18n();
        }
        return new MessageSource("", locale, "Could not find locale messages.");
    }

    public boolean exists(String messageId, String locale) {
        //
        return this.messageSourceRepository.existsByMessageIdAndLocale(messageId, locale);
    }

    public void update(MessageSource messageSource) {
        //
        this.messageSourceRepository.save(new MessageSourceJpo(messageSource));
    }

    public void delete(String messageId, String locale) {
        //
        this.messageSourceRepository.deleteByMessageIdAndLocale(messageId, locale);
    }
}
