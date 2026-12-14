package com.yurt.model;

/**
 * Abstract Class 2 (2. Kişi): Tüm oda türleri (StandartOda, OzelOda) için
 * ortak alanları ve kapasite/doluluk davranışlarını tanımlayan soyut temel sınıf.
 */
public abstract class AbstractRoom {

    private int id;
    private int buildingId;
    private String odaNo;
    private String bina;
    private String binaKodu;
    private int kat;
    private int kapasite;
    private String ozellikler;
    private boolean aktif;

    protected AbstractRoom(
            int id,
            int buildingId,
            String odaNo,
            String bina,
            String binaKodu,
            int kat,
            int kapasite,
            String ozellikler,
            boolean aktif
    ) {
        this.id = id;
        this.buildingId = buildingId;
        this.odaNo = odaNo;
        this.bina = bina;
        this.binaKodu = binaKodu;
        this.kat = kat;
        this.kapasite = kapasite;
        this.ozellikler = ozellikler;
        this.aktif = aktif;
    }

    /**
     * Arayüzde gösterilecek oda tipi adı (ör. "Standart Oda", "Özel Oda").
     */
    public abstract String getRoomType();

    /**
     * Veritabanı CHECK kısıtıyla eşleşen oda tipi kodu ("STANDART" veya "OZEL").
     */
    public abstract String getRoomTypeCode();

    public boolean hasAvailableCapacity(int currentOccupants) {
        return currentOccupants < kapasite;
    }

    public int getOccupancyPercent(int currentOccupants) {
        if (kapasite <= 0) {
            return 0;
        }
        return (currentOccupants * 100) / kapasite;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(int buildingId) {
        this.buildingId = buildingId;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public String getBina() {
        return bina;
    }

    public void setBina(String bina) {
        this.bina = bina;
    }

    public String getBinaKodu() {
        return binaKodu;
    }

    public void setBinaKodu(String binaKodu) {
        this.binaKodu = binaKodu;
    }

    public int getKat() {
        return kat;
    }

    public void setKat(int kat) {
        this.kat = kat;
    }

    public int getKapasite() {
        return kapasite;
    }

    public void setKapasite(int kapasite) {
        this.kapasite = kapasite;
    }

    public String getOzellikler() {
        return ozellikler;
    }

    public void setOzellikler(String ozellikler) {
        this.ozellikler = ozellikler;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return (binaKodu != null && !binaKodu.isBlank() ? binaKodu + " / " : "")
                + "Oda " + odaNo + " (" + getRoomType() + ", Kapasite: " + kapasite + ")";
    }
}
