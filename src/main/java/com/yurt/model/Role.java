package com.yurt.model;

/**
 * Sistemdeki kullanıcı rollerini tanımlar.
 */
public enum Role {
    OGRENCI("OGRENCI", "Öğrenci"),
    YURT_PERSONELI("YURT_PERSONELI", "Yurt Personeli");

    private final String code;
    private final String displayName;

    Role(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Veritabanındaki rol metnini (ör. "OGRENCI") ilgili Role sabitine dönüştürür.
     */
    public static Role fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Rol kodu boş olamaz.");
        }
        String normalized = code.trim().toUpperCase();
        for (Role role : values()) {
            if (role.code.equals(normalized)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Geçersiz rol kodu: " + code);
    }
}
