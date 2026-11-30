package io.auction.i18n.store.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageSourceRepository extends JpaRepository<MessageSourceJpo, String> {
    //
    MessageSourceJpo queryByMessageIdAndLocale(String messageId, String locale);
    boolean existsByMessageIdAndLocale(String messageId, String locale);
    void deleteByMessageIdAndLocale(String messageId, String locale);
}
