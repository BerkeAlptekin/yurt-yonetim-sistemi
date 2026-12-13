package com.yurt.model;

import java.util.Collections;
import java.util.List;

/**
 * AbstractUser soyut sınıfından türetilen somut Öğrenci modeli.
 */
public class Ogrenci extends AbstractUser {

    private static final List<ScreenType> OGRENCI_EKRANLARI = Collections.unmodifiableList(List.of(
            ScreenType.OGRENCI_PROFIL,
            ScreenType.OGRENCI_ODA_ARKADASLARIM,
            ScreenType.OGRENCI_IZIN_OLUSTUR,
            ScreenType.OGRENCI_IZIN_GECMISI
    ));

    private int ogrenciId;
    private String ogrenciNo;
    private String adres;
    private String bolum;
    private String acilDurumIletisim;
    private String kayitTarihi;

    public Ogrenci(
            int id,
            String kullaniciAdi,
            String ad,
            String soyad,
            String email,
            String telefon,
            String sifre,
            boolean aktif,
            int ogrenciId,
            String ogrenciNo,
            String adres,
            String bolum,
            String acilDurumIletisim,
            String kayitTarihi
    ) {
        super(id, kullaniciAdi, ad, soyad, email, telefon, sifre, aktif);
        this.ogrenciId = ogrenciId;
        this.ogrenciNo = ogrenciNo;
        this.adres = adres;
        this.bolum = bolum;
        this.acilDurumIletisim = acilDurumIletisim;
        this.kayitTarihi = kayitTarihi;
    }

    @Override
    public Role getRole() {
        return Role.OGRENCI;
    }

    @Override
    public List<ScreenType> getAllowedScreens() {
        return OGRENCI_EKRANLARI;
    }

    public int getOgrenciId() {
        return ogrenciId;
    }

    public void setOgrenciId(int ogrenciId) {
        this.ogrenciId = ogrenciId;
    }

    public String getOgrenciNo() {
        return ogrenciNo;
    }

    public void setOgrenciNo(String ogrenciNo) {
        this.ogrenciNo = ogrenciNo;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public String getBolum() {
        return bolum;
    }

    public void setBolum(String bolum) {
        this.bolum = bolum;
    }

    public String getAcilDurumIletisim() {
        return acilDurumIletisim;
    }

    public void setAcilDurumIletisim(String acilDurumIletisim) {
        this.acilDurumIletisim = acilDurumIletisim;
    }

    public String getKayitTarihi() {
        return kayitTarihi;
    }

    public void setKayitTarihi(String kayitTarihi) {
        this.kayitTarihi = kayitTarihi;
    }
}
