package com.yurt.service;

/**
 * İş kuralları veya form alanı doğrulamaları başarısız olduğunda fırlatılır.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
