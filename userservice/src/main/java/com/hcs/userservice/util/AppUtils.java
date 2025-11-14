package com.hcs.userservice.util;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Utility class for common operations
 */
public class AppUtils {

    private static final SecureRandom random = new SecureRandom();
    private static final String ALPHANUMERIC = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    /**
     * Generate random alphanumeric string
     */
    public static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUMERIC.charAt(random.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }

    /**
     * Generate UUID as string
     */
    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * Mask email for privacy
     */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];

        if (username.length() <= 2) {
            return email;
        }

        String masked = username.charAt(0) + "***" + username.charAt(username.length() - 1);
        return masked + "@" + domain;
    }

    /**
     * Mask phone number for privacy
     */
    public static String maskPhoneNumber(String phone) {
        if (phone == null || phone.length() < 4) {
            return phone;
        }
        return "***" + phone.substring(phone.length() - 4);
    }
}

