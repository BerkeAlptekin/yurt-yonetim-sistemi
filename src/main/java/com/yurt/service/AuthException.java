package com.yurt.service;

/**
 * Kimlik doğrulama (giriş veya aktif hesap kontrolü) başarısız olduğunda fırlatılır.
 */
public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
