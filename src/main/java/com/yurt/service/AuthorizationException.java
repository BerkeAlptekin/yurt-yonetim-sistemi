package com.yurt.service;

/**
 * Rol veya kayıt sahipliği yetki kontrolü ihlal edildiğinde fırlatılır.
 */
public class AuthorizationException extends RuntimeException {
    public AuthorizationException(String message) {
        super(message);
    }
}
