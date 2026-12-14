package com.yurt.model;

/**
 * Öğrencinin "Odam ve Oda Arkadaşlarım" ekranında görüntüleyebileceği
 * izin verilen temel oda arkadaşı bilgilerini taşıyan kayıt.
 */
public record RoommateInfo(
        String studentNo,
        String adSoyad,
        String bolum
) {
}
