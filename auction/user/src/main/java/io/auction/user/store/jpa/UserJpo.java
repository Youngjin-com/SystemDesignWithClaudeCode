package io.auction.user.store.jpa;

import io.auction.user.aggregate.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_USER", comment = "사용자")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(8)", comment = "")
    private String userId;
    @Column(length = 30, comment = "이메일")
    private String email;
    @Column(length = 20, comment = "이름")
    private String name;

    public UserJpo(User user) {
        //
        this.userId = user.getUserId();
        this.email = user.getEmail();
        this.name = user.getName();
    }

    public User toUser() {
        //
        return new User(this.userId,
            this.email,
            this.name);
    }
}
