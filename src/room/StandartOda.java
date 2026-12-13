package room;

public class StandartOda extends AbstractRoom {
    public StandartOda(String odaNo, String bina, int kapasite, String ozellikler) {
        super(odaNo, bina, kapasite, ozellikler);
    }

    @Override
    public String getRoomType() {
        return "Standart Oda";
    }
}