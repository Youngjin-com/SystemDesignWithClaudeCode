package io.auction.passport.command;

import io.auction.message.AbstractedCommand;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken extends AbstractedCommand {
    //
    private transient String id;
}

