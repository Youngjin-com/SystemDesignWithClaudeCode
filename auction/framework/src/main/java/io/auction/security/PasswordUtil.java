package io.auction.security;

public class PasswordUtil {
    //
    public static String encrypt(String plainValue) {
        //
        //BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        //return passwordEncoder.encode(plainValue);
        return plainValue;
    }

    public static boolean matches(String encryptedValue, String plainValue) {
        //
        //BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        //return passwordEncoder.matches(plainValue, encryptedValue);
        return encryptedValue.equals(plainValue);
    }
}
