package room;

public abstract class AbstractRoom {
    private String odaNo;
    private String bina;
    private int kapasite;
    private String ozellikler;

    public AbstractRoom(String odaNo, String bina, int kapasite, String ozellikler) {
        this.odaNo = odaNo;
        this.bina = bina;
        this.kapasite = kapasite;
        this.ozellikler = ozellikler;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public String getBina() {
        return bina;
    }

    public int getKapasite() {
        return kapasite;
    }

    public String getOzellikler() {
        return ozellikler;
    }

    public abstract String getRoomType();

    public boolean hasAvailableCapacity(int currentOccupants) {
        return currentOccupants < kapasite;
    }

    @Override
    public String toString() {
        return "[" + getRoomType() + "] Oda: " + odaNo +
                " | Bina: " + bina +
                " | Kapasite: " + kapasite +
                " | Ozellikler: " + ozellikler;
    }
}