package com.yurt.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Şifre özetleme (SHA-256) ve doğrulama işlemlerini yöneten yardımcı sınıf.
 */
public final class PasswordUtil {

    private PasswordUtil() {
        // Yardımcı sınıf — örneklenemez.
    }

    /**
     * Verilen düz metin şifrenin küçük harfli SHA-256 hex özetini üretir.
     */
    public static String sha256(String plainText) {
        if (plainText == null) {
            throw new IllegalArgumentException("Şifre null olamaz.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algoritması bu JDK ortamında bulunamadı.", e);
        }
    }

    /**
     * Girilen düz metin şifreyi veritabanında kayıtlı SHA-256 özeti ile sabit zamanlı karşılaştırır.
     */
    public static boolean verify(String plainText, String storedHash) {
        if (plainText == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String computed = sha256(plainText);
        return MessageDigest.isEqual(
                computed.getBytes(StandardCharsets.UTF_8),
                storedHash.trim().toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }
}
