package io.auction.i18n.store.jpa;

import io.auction.i18n.aggregate.MessageSource;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "TB_I18N", comment = "다국어")
@IdClass(value = MessageSourceJpo.MessageSourceKey.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageSourceJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(36)", comment = "식별자")
    private String messageId;
    @Id
    @Column(columnDefinition = "varchar(36)", comment = "로케일")
    private String locale;
    @Column(comment = "메시지")
    @Lob
    private String message;

    public MessageSourceJpo(MessageSource messageSource) {
        //
        this.messageId = messageSource.getMessageId();
        this.locale = messageSource.getLocale();
        this.message = messageSource.getMessage();
    }

    public MessageSource toI18n() {
        //
        return new MessageSource(messageId, locale, message);
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MessageSourceKey implements Serializable {
        //
        private String messageId;
        private String locale;
    }
}
