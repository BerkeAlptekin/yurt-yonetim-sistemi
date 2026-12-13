package com.yurt.model;

import java.util.Objects;

/**
 * Öğrenci bilgilerini ve varsa aktif oda/bina yerleştirmesini bir arada taşıyan görünüm modeli.
 */
public class StudentListItem {

    private final Ogrenci ogrenci;
    private final Integer roomId;
    private final String roomNo;
    private final String buildingName;
    private final String buildingCode;
    private final String roomType;
    private final Integer roomCapacity;

    public StudentListItem(
            Ogrenci ogrenci,
            Integer roomId,
            String roomNo,
            String buildingName,
            String buildingCode,
            String roomType,
            Integer roomCapacity
    ) {
        this.ogrenci = Objects.requireNonNull(ogrenci, "Ogrenci nesnesi null olamaz.");
        this.roomId = roomId;
        this.roomNo = roomNo;
        this.buildingName = buildingName;
        this.buildingCode = buildingCode;
        this.roomType = roomType;
        this.roomCapacity = roomCapacity;
    }

    public Ogrenci getOgrenci() {
        return ogrenci;
    }

    public int getOgrenciId() {
        return ogrenci.getOgrenciId();
    }

    public String getOgrenciNo() {
        return ogrenci.getOgrenciNo();
    }

    public String getAdSoyad() {
        return ogrenci.getAdSoyad();
    }

    public String getKullaniciAdi() {
        return ogrenci.getKullaniciAdi();
    }

    public String getEmail() {
        return ogrenci.getEmail();
    }

    public String getTelefon() {
        return ogrenci.getTelefon();
    }

    public String getBolum() {
        return ogrenci.getBolum();
    }

    public Integer getRoomId() {
        return roomId;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public String getBuildingCode() {
        return buildingCode;
    }

    public String getRoomType() {
        return roomType;
    }

    public Integer getRoomCapacity() {
        return roomCapacity;
    }

    public String getOdaBilgisi() {
        if (roomNo == null || roomNo.isBlank()) {
            return "Yerleştirilmedi";
        }
        if (buildingCode != null && !buildingCode.isBlank()) {
            return buildingCode + " / " + roomNo;
        }
        return roomNo;
    }

    public boolean isAktif() {
        return ogrenci.isAktif();
    }

    public String getDurumMetni() {
        return ogrenci.isAktif() ? "Aktif" : "Pasif";
    }
}
