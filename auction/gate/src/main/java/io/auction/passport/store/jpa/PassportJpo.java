package io.auction.passport.store.jpa;

import io.auction.passport.aggregate.Passport;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_PASSPORT",
        indexes = {
            @Index(name = "IX_EMAIL", columnList = "email", unique = true)
        }, comment = "인증")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PassportJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(8)", comment = "식별자")
    private String passportId;
    @Column(length = 30, comment = "이메일")
    private String email;
    @Column(length = 20, comment = "이름")
    private String name;
    @Column(length = 60, comment = "비밀번호")
    private String password;
    //
    @Column(comment = "버전")
    @Version
    private long revision;

    public PassportJpo(Passport passport) {
        //
        this.passportId = passport.getPassportId();
        this.email = passport.getEmail();
        this.name = passport.getName();
        this.password = passport.getPassword();
        //
        this.revision = passport.getRevision();
    }

    public Passport toPassport() {
        //
        return new Passport(this.passportId,
                this.email, this.name,
                this.password,
                this.revision);
    }
}
