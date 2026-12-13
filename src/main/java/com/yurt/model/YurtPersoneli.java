package com.yurt.model;

import java.util.Collections;
import java.util.List;

/**
 * AbstractUser soyut sınıfından türetilen somut Yurt Personeli modeli.
 */
public class YurtPersoneli extends AbstractUser {

    private static final List<ScreenType> PERSONEL_EKRANLARI = Collections.unmodifiableList(List.of(
            ScreenType.PERSONEL_OGRENCI_YONETIMI,
            ScreenType.PERSONEL_ODA_YONETIMI,
            ScreenType.PERSONEL_YERLESTIRME,
            ScreenType.PERSONEL_IZIN_ONAY,
            ScreenType.PERSONEL_IZIN_RAPOR
    ));

    private int personelId;
    private String personelNo;
    private String unvan;

    public YurtPersoneli(
            int id,
            String kullaniciAdi,
            String ad,
            String soyad,
            String email,
            String telefon,
            String sifre,
            boolean aktif,
            int personelId,
            String personelNo,
            String unvan
    ) {
        super(id, kullaniciAdi, ad, soyad, email, telefon, sifre, aktif);
        this.personelId = personelId;
        this.personelNo = personelNo;
        this.unvan = unvan;
    }

    @Override
    public Role getRole() {
        return Role.YURT_PERSONELI;
    }

    @Override
    public List<ScreenType> getAllowedScreens() {
        return PERSONEL_EKRANLARI;
    }

    public int getPersonelId() {
        return personelId;
    }

    public void setPersonelId(int personelId) {
        this.personelId = personelId;
    }

    public String getPersonelNo() {
        return personelNo;
    }

    public void setPersonelNo(String personelNo) {
        this.personelNo = personelNo;
    }

    public String getUnvan() {
        return unvan;
    }

    public void setUnvan(String unvan) {
        this.unvan = unvan;
    }
}
