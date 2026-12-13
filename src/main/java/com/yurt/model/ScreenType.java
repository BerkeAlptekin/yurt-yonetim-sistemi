package com.yurt.model;

/**
 * Rol bazlı yetkilendirme ve dinamik ana menü oluşturma için sistem ekran kimlikleri.
 */
public enum ScreenType {
    // Öğrenci Ekranları
    OGRENCI_PROFIL("Profilim"),
    OGRENCI_ODA_ARKADASLARIM("Odam ve Oda Arkadaşlarım"),
    OGRENCI_IZIN_OLUSTUR("İzin Talebi Oluştur"),
    OGRENCI_IZIN_GECMISI("İzinlerim ve Bildirimler"),

    // Yurt Personeli Ekranları
    PERSONEL_OGRENCI_YONETIMI("Öğrenci Yönetimi"),
    PERSONEL_ODA_YONETIMI("Oda Yönetimi"),
    PERSONEL_YERLESTIRME("Yerleştirme ve Doluluk"),
    PERSONEL_IZIN_ONAY("İzin Talepleri (Onay/Red)"),
    PERSONEL_IZIN_RAPOR("İzinli Öğrenci Raporu");

    private final String displayName;

    ScreenType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
