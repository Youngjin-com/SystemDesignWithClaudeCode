package io.auction.preliminary.aggregate;

import io.auction.preliminary.command.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Preliminary {
  //
  private static final Logger logger = LoggerFactory.getLogger(Preliminary.class);
  /**
   * 영문 대소문자와 숫자로 구성한 8자리
   */
  private String preliminaryId;
  //
  private String email;
  private String name;
  //
  private Secret secret;
  //
  private long revision;

  public Preliminary(CreatePreliminary command) {
    //
    this.preliminaryId = command.getPreliminaryId();
    this.email = command.getEmail();
    this.name = command.getName();
    //
    this.secret = new Secret();
  }

  public Preliminary(CreateVerifiedPreliminary command) {
    //
    this.preliminaryId = command.getPreliminaryId();
    this.email = command.getEmail();
    this.name = command.getName();
    //
    this.secret = Secret.verifiedSecret();
  }

  public void verifySecret(VerifyPreliminary command) {
    //
    this.secret.verify(command);
  }

  public void reissueSecret(ReissuePreliminarySecret command) {
    //
    this.secret = new Secret();
  }

  public void expireSecret(ExpireSecret command) {
    //
    this.secret.expire();
  }
}
