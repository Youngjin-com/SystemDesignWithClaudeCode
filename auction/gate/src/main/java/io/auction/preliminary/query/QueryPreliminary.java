package io.auction.preliminary.query;

import io.auction.Validatable;
import io.auction.message.AbstractedQuery;
import io.auction.preliminary.aggregate.SecretState;
import io.auction.util.EmailUtil;
import io.auction.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryPreliminary extends AbstractedQuery implements Validatable {
  /**
   * 알파벳 대문자, 소문자, 숫자로 구성된 8자리
   */
  private String preliminaryId;

  @Override
  public void validate() {
    //
    if (StringUtil.isEmpty(preliminaryId)) {
      throw new IllegalArgumentException("The preliminaryId is empty.");
    }
  }
}
