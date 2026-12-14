package com.yurt.model;

/**
 * AbstractRoom soyut sınıfından türetilen Standart Oda alt sınıfı.
 */
public class StandartOda extends AbstractRoom {

    public StandartOda(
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
        super(id, buildingId, odaNo, bina, binaKodu, kat, kapasite, ozellikler, aktif);
    }

    @Override
    public String getRoomType() {
        return "Standart Oda";
    }

    @Override
    public String getRoomTypeCode() {
        return "STANDART";
    }
}
