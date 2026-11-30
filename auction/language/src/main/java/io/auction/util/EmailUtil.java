package io.auction.util;

import java.util.regex.Pattern;

public class EmailUtil {
    //
    private static final String PATTERN = "^[_a-z0-9-]+(.[_a-z0-9-]+)*@(?:\\w+\\.)+\\w+$";

    /**
     * 올바른 이메일 형식인지 검사한다.
     * @param value
     * @return
     */
    public static boolean validate(String value) {
        //
        return Pattern.matches(PATTERN, value);
    }
}
