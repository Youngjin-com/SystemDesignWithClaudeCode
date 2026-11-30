package io.auction.passport.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreatePassport {
    //
    private String passportId;
    private String email;
    private String name;
    private transient String password;

    public void validate() {
        //
    }
}
