package io.auction.preliminary.store.jpa;

import io.auction.preliminary.aggregate.Preliminary;
import io.auction.preliminary.aggregate.Secret;
import io.auction.preliminary.aggregate.SecretState;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_PRELIMINARY",
        indexes = {
            @Index(name = "IX_EMAIL", columnList = "email", unique = false)
        }, comment = "예비사용자")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PreliminaryJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(8)", comment = "식별자")
    private String preliminaryId;
    //
    @Column(length = 30, comment = "이메일")
    private String email;
    @Column(length = 20, comment = "이름")
    private String name;
    //
    @Column(length = 6, comment = "인증코드")
    private String secret;
    @Column(comment = "인증코드만료일시")
    private long expireTime;
    @Column(length = 8, comment = "인증코드상태")
    private String state;
    //
    @Column(comment = "버전")
    @Version
    private long revision;

    public PreliminaryJpo(Preliminary preliminary) {
        //
        this.preliminaryId = preliminary.getPreliminaryId();
        //
        this.email = preliminary.getEmail();
        this.name = preliminary.getName();
        //
        this.secret = preliminary.getSecret().getValue();
        this.expireTime = preliminary.getSecret().getExpireTime();
        this.state = preliminary.getSecret().getState().toString();
        //
        this.revision = preliminary.getRevision();
    }

    public Preliminary toPreliminary() {
        //
        return new Preliminary(this.preliminaryId,
                this.email, this.name,
                new Secret(this.secret, this.expireTime, SecretState.valueOf(this.state)),
                this.revision);
    }
}
