package placement;

import dao.PlacementDAO;
import dao.RoomDAO;
import room.AbstractRoom;
import java.util.List;

public class PlacementFacade {
    private RoomDAO roomDAO;
    private PlacementDAO placementDAO;

    public PlacementFacade(RoomDAO roomDAO, PlacementDAO placementDAO) {
        this.roomDAO = roomDAO;
        this.placementDAO = placementDAO;
    }

    public int getActiveOccupantCount(AbstractRoom room) {
        return placementDAO.getActivePlacementsByRoomNo(room.getOdaNo()).size();
    }

    public boolean hasActivePlacementInAnotherRoom(String studentNo, String targetRoomNo) {
        PlacementRecord active = placementDAO.findActivePlacementByStudentNo(studentNo);
        return active != null && !active.getRoom().getOdaNo().equalsIgnoreCase(targetRoomNo);
    }

    public String placeStudent(String studentNo, String studentName, String targetRoomNo, String startDate, String endDate) {
        AbstractRoom targetRoom = roomDAO.findByRoomNo(targetRoomNo);
        if (targetRoom == null) {
            return "Hata: Hedef oda bulunamadi (" + targetRoomNo + ").";
        }

        if (hasActivePlacementInAnotherRoom(studentNo, targetRoom.getOdaNo())) {
            return "Hata: Ogrenci zaten baska bir odada aktif yerlestirmeye sahip!";
        }

        int currentCount = getActiveOccupantCount(targetRoom);
        if (!targetRoom.hasAvailableCapacity(currentCount)) {
            return "Hata: " + targetRoom.getOdaNo() + " nolu odanin kapasitesi dolu!";
        }

        PlacementRecord newRecord = new PlacementRecord(studentNo, studentName, targetRoom, startDate, endDate);
        placementDAO.savePlacement(newRecord);
        return "Basarili: " + studentName + " (" + studentNo + ") -> Oda " + targetRoom.getOdaNo() + " yerlestirildi.";
    }

    public String changeRoom(String studentNo, String newRoomNo, String startDate, String endDate) {
        PlacementRecord activeRecord = placementDAO.findActivePlacementByStudentNo(studentNo);
        if (activeRecord == null) {
            return "Hata: Ogrencinin aktif bir oda kaydi bulunamadi.";
        }

        AbstractRoom newRoom = roomDAO.findByRoomNo(newRoomNo);
        if (newRoom == null) {
            return "Hata: Yeni oda bulunamadi (" + newRoomNo + ").";
        }

        int currentCount = getActiveOccupantCount(newRoom);
        if (!newRoom.hasAvailableCapacity(currentCount)) {
            return "Hata: Yeni oda (" + newRoom.getOdaNo() + ") kapasitesi dolu, degisiklik yapilamadi!";
        }

        activeRecord.setActive(false);
        PlacementRecord updatedRecord = new PlacementRecord(
                activeRecord.getStudentNo(),
                activeRecord.getStudentName(),
                newRoom,
                startDate,
                endDate
        );
        placementDAO.savePlacement(updatedRecord);
        return "Basarili: " + activeRecord.getStudentName() + " yeni odaya (" + newRoom.getOdaNo() + ") alindi.";
    }

    public List<PlacementRecord> getRoommates(String roomNo) {
        return placementDAO.getActivePlacementsByRoomNo(roomNo);
    }

    public int getRoomOccupancyPercent(String roomNo) {
        AbstractRoom room = roomDAO.findByRoomNo(roomNo);
        if (room == null || room.getKapasite() <= 0) {
            return 0;
        }
        int activeCount = getActiveOccupantCount(room);
        return (activeCount * 100) / room.getKapasite();
    }
}