package room;

public class OzelOda extends AbstractRoom {
    public OzelOda(String odaNo, String bina, int kapasite, String ozellikler) {
        super(odaNo, bina, kapasite, ozellikler);
    }

    @Override
    public String getRoomType() {
        return "Ozel Oda";
    }
}