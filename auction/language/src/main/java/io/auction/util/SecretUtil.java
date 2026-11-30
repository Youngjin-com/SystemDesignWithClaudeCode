package io.auction.util;

import java.security.SecureRandom;

public class SecretUtil {
    /**
     * 숫자로 구성된 6자리 랜덤 번호를 생성한다.
     * @return
     */
    public static String build() {
        //
        return build(6);
    }

    /**
     * 숫자로 구성된 length 길이의 랜덤 번호를 생성한다.
     * @param length
     * @return
     */
    private static String build(int length) {
        //
        String candidates = "0123456789";
        StringBuilder result = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = new SecureRandom().nextInt(10);
            result.append(candidates.charAt(index));
        }
        return result.toString();
    }

    /**
     * 숫자와 문자로 구성된 length 길이의 랜덤 난수를 생성한다.
     * @param length
     * @return
     */
    private static String generateNumbers(int length) {
        //
        String candidates = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        StringBuilder result = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = new SecureRandom().nextInt(10);
            result.append(candidates.charAt(index));
        }
        return result.toString();
    }
}

