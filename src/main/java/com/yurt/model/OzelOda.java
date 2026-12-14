package com.yurt.model;

/**
 * AbstractRoom soyut sınıfından türetilen Özel Oda alt sınıfı.
 */
public class OzelOda extends AbstractRoom {

    public OzelOda(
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
        return "Özel Oda";
    }

    @Override
    public String getRoomTypeCode() {
        return "OZEL";
    }
}
