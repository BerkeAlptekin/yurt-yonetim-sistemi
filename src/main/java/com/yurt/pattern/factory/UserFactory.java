package com.yurt.pattern.factory;

import com.yurt.model.AbstractUser;
import com.yurt.model.Ogrenci;
import com.yurt.model.Role;
import com.yurt.model.YurtPersoneli;

/**
 * Factory Tasarım Deseni:
 * Giriş veya kayıt sırasında kullanıcı rolüne göre doğru AbstractUser
 * alt sınıfının (Ogrenci veya YurtPersoneli) üretimini kapsüller.
 * Böylece UI ve DAO katmanları somut alt sınıfların kurucularına doğrudan bağımlı kalmaz.
 */
public final class UserFactory {

    private UserFactory() {
        // Fabrika sınıfı — doğrudan örneklenmez.
    }

    /**
     * Rol enum'una göre polimorfik AbstractUser nesnesi üretir.
     */
    public static AbstractUser createUser(Role role, UserCreationData data) {
        if (role == null) {
            throw new IllegalArgumentException("Kullanıcı üretimi için rol null olamaz.");
        }
        if (data == null) {
            throw new IllegalArgumentException("Kullanıcı üretim verisi (UserCreationData) null olamaz.");
        }

        return switch (role) {
            case OGRENCI -> new Ogrenci(
                    data.getId(),
                    data.getKullaniciAdi(),
                    data.getAd(),
                    data.getSoyad(),
                    data.getEmail(),
                    data.getTelefon(),
                    data.getSifre(),
                    data.isAktif(),
                    data.getOgrenciId(),
                    data.getOgrenciNo(),
                    data.getAdres(),
                    data.getBolum(),
                    data.getAcilDurumIletisim(),
                    data.getKayitTarihi()
            );
            case YURT_PERSONELI -> new YurtPersoneli(
                    data.getId(),
                    data.getKullaniciAdi(),
                    data.getAd(),
                    data.getSoyad(),
                    data.getEmail(),
                    data.getTelefon(),
                    data.getSifre(),
                    data.isAktif(),
                    data.getPersonelId(),
                    data.getPersonelNo(),
                    data.getUnvan()
            );
        };
    }

    /**
     * Veritabanından veya formdan gelen rol koduna göre (ör. "OGRENCI") AbstractUser üretir.
     */
    public static AbstractUser createUser(String roleCode, UserCreationData data) {
        Role role = Role.fromCode(roleCode);
        return createUser(role, data);
    }
}
