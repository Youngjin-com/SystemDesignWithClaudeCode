package io.auction.passport.command;

import io.auction.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangePassword {
    //
    private transient String passportId;
    private String currentPassword;
    private String nextPassword;
    private String confirmedPassword;

    public void validate() {
        //
        if (StringUtil.isEmpty(passportId)) {
            throw new IllegalArgumentException("Passport ID is empty.");
        }
        if (StringUtil.isEmpty(currentPassword)) {
            throw new IllegalArgumentException("The current password is empty.");
        }
        if (StringUtil.isEmpty(nextPassword)) {
            throw new IllegalArgumentException("The password to be changed is empty.");
        }
        if (StringUtil.isEmpty(confirmedPassword)) {
            throw new IllegalArgumentException("Confirmation password is empty.");
        }
        // TODO 비밀번호 작성 규칙 검사
        if (!nextPassword.equals(confirmedPassword)) {
            throw new IllegalArgumentException("The password to change and the password for confirmation are different.");
        }
    }
}
