package io.auction.i18n.aggregate;

import io.auction.i18n.command.ChangeMessageSource;
import io.auction.i18n.command.CreateMessageSource;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageSource {
    //
    private String messageId;
    private String locale;
    private String message;

    public MessageSource(CreateMessageSource command) {
        //
        this.messageId = command.getMessageId();
        this.locale = command.getLocale();
        this.message = command.getMessage();
    }

    public void changeMessageSource(ChangeMessageSource command) {
        //
        this.message = command.getMessage();
    }

    public String formattedMessage(Object... args) {
        //
        return String.format(this.message, args);
    }
}
