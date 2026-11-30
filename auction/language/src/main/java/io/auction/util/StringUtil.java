package io.auction.util;

public class StringUtil {
    /**
     * 빈문자열을 반환한다.
     * @return
     */
    public static String empty() {
        //
        return "";
    }

    /**
     * 문자열이 비어있는지(null || blank) 검사한다.
     * @param value
     * @return
     */
    public static boolean isEmpty(String value) {
        //
        return value == null || value.isBlank();
    }

}
