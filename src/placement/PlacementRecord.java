package placement;

import room.AbstractRoom;

public class PlacementRecord {
    private String studentNo;
    private String studentName;
    private AbstractRoom room;
    private String startDate;
    private String endDate;
    private boolean active;

    public PlacementRecord(String studentNo, String studentName, AbstractRoom room, String startDate, String endDate) {
        this.studentNo = studentNo;
        this.studentName = studentName;
        this.room = room;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = true;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public String getStudentName() {
        return studentName;
    }

    public AbstractRoom getRoom() {
        return room;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Ogrenci: " + studentName + " (" + studentNo + ")" +
                " | Oda: " + room.getOdaNo() + " (" + room.getBina() + ")" +
                " | Tarih: " + startDate + " - " + endDate +
                " | Aktif: " + (active ? "Evet" : "Hayir");
    }
}