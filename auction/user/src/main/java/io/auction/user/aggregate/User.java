package io.auction.user.aggregate;

import io.auction.user.command.CreateUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    //
    private String userId;
    private String email;
    private String name;

    public User(CreateUser command) {
        //
        this.userId = command.getUserId();
        this.email = command.getEmail();
        this.name = command.getName();
    }
}
