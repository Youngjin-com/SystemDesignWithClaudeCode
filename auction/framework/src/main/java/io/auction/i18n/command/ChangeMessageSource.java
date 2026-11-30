package io.auction.i18n.command;

import io.auction.message.AbstractedCommand;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangeMessageSource extends AbstractedCommand {
    //
    private String messageId;
    private String locale;
    private String message;
}
