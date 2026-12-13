package com.yurt.model;

import java.util.List;

/**
 * Abstract Class 1: Tüm kullanıcı türleri (Ogrenci, YurtPersoneli) için
 * ortak özellikleri ve rol bazlı soyut/ortak davranışları tanımlar.
 */
public abstract class AbstractUser {

    private int id;
    private String kullaniciAdi;
    private String ad;
    private String soyad;
    private String email;
    private String telefon;
    private String sifre;
    private boolean aktif;

    protected AbstractUser(
            int id,
            String kullaniciAdi,
            String ad,
            String soyad,
            String email,
            String telefon,
            String sifre,
            boolean aktif
    ) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.ad = ad;
        this.soyad = soyad;
        this.email = email;
        this.telefon = telefon;
        this.sifre = sifre;
        this.aktif = aktif;
    }

    /**
     * Somut alt sınıfın kullanıcı rolünü döndürür.
     */
    public abstract Role getRole();

    /**
     * Kullanıcının rolüne göre erişmesine izin verilen ekran listesini döndürür.
     */
    public abstract List<ScreenType> getAllowedScreens();

    /**
     * Kullanıcının belirtilen ekrana erişim yetkisi olup olmadığını kontrol eder.
     */
    public boolean canAccessScreen(ScreenType screen) {
        return screen != null && getAllowedScreens().contains(screen);
    }

    public String getAdSoyad() {
        String first = ad == null ? "" : ad.trim();
        String last = soyad == null ? "" : soyad.trim();
        return (first + " " + last).trim();
    }

    public boolean isOgrenci() {
        return getRole() == Role.OGRENCI;
    }

    public boolean isPersonel() {
        return getRole() == Role.YURT_PERSONELI;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return getAdSoyad() + " (" + getRole().getDisplayName() + ")";
    }
}
