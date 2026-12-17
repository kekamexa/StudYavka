package ru.novsu.studyavka.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Хеширование пароля алгоритмом SHA-256 (так пароли хранятся в таблице users). */
public final class Hash {

    private Hash() {
    }

    public static String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
