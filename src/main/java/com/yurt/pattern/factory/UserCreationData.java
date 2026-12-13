package com.yurt.pattern.factory;

/**
 * UserFactory tarafından Ogrenci veya YurtPersoneli nesnesi oluşturulurken
 * kullanılan parametre taşıyıcı (Builder destekli) sınıf.
 */
public class UserCreationData {

    private int id;
    private String kullaniciAdi;
    private String ad;
    private String soyad;
    private String email;
    private String telefon;
    private String sifre;
    private boolean aktif = true;

    // Öğrenciye özgü alanlar
    private int ogrenciId;
    private String ogrenciNo;
    private String adres;
    private String bolum;
    private String acilDurumIletisim;
    private String kayitTarihi;

    // Personele özgü alanlar
    private int personelId;
    private String personelNo;
    private String unvan;

    public static Builder builder() {
        return new Builder();
    }

    public int getId() {
        return id;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getAd() {
        return ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefon() {
        return telefon;
    }

    public String getSifre() {
        return sifre;
    }

    public boolean isAktif() {
        return aktif;
    }

    public int getOgrenciId() {
        return ogrenciId;
    }

    public String getOgrenciNo() {
        return ogrenciNo;
    }

    public String getAdres() {
        return adres;
    }

    public String getBolum() {
        return bolum;
    }

    public String getAcilDurumIletisim() {
        return acilDurumIletisim;
    }

    public String getKayitTarihi() {
        return kayitTarihi;
    }

    public int getPersonelId() {
        return personelId;
    }

    public String getPersonelNo() {
        return personelNo;
    }

    public String getUnvan() {
        return unvan;
    }

    public static class Builder {
        private final UserCreationData data = new UserCreationData();

        public Builder id(int id) {
            data.id = id;
            return this;
        }

        public Builder kullaniciAdi(String kullaniciAdi) {
            data.kullaniciAdi = kullaniciAdi;
            return this;
        }

        public Builder ad(String ad) {
            data.ad = ad;
            return this;
        }

        public Builder soyad(String soyad) {
            data.soyad = soyad;
            return this;
        }

        public Builder email(String email) {
            data.email = email;
            return this;
        }

        public Builder telefon(String telefon) {
            data.telefon = telefon;
            return this;
        }

        public Builder sifre(String sifre) {
            data.sifre = sifre;
            return this;
        }

        public Builder aktif(boolean aktif) {
            data.aktif = aktif;
            return this;
        }

        public Builder ogrenciId(int ogrenciId) {
            data.ogrenciId = ogrenciId;
            return this;
        }

        public Builder ogrenciNo(String ogrenciNo) {
            data.ogrenciNo = ogrenciNo;
            return this;
        }

        public Builder adres(String adres) {
            data.adres = adres;
            return this;
        }

        public Builder bolum(String bolum) {
            data.bolum = bolum;
            return this;
        }

        public Builder acilDurumIletisim(String acilDurumIletisim) {
            data.acilDurumIletisim = acilDurumIletisim;
            return this;
        }

        public Builder kayitTarihi(String kayitTarihi) {
            data.kayitTarihi = kayitTarihi;
            return this;
        }

        public Builder personelId(int personelId) {
            data.personelId = personelId;
            return this;
        }

        public Builder personelNo(String personelNo) {
            data.personelNo = personelNo;
            return this;
        }

        public Builder unvan(String unvan) {
            data.unvan = unvan;
            return this;
        }

        public UserCreationData build() {
            return data;
        }
    }
}
