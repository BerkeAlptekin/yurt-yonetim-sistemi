package dao;

import placement.PlacementRecord;
import java.util.ArrayList;
import java.util.List;

public class PlacementDAO {
    private List<PlacementRecord> placements = new ArrayList<>();

    public void savePlacement(PlacementRecord record) {
        placements.add(record);
    }

    public List<PlacementRecord> getAllPlacements() {
        return new ArrayList<>(placements);
    }

    public List<PlacementRecord> getActivePlacementsByRoomNo(String roomNo) {
        List<PlacementRecord> activeList = new ArrayList<>();
        for (PlacementRecord r : placements) {
            if (r.isActive() && r.getRoom().getOdaNo().equalsIgnoreCase(roomNo.trim())) {
                activeList.add(r);
            }
        }
        return activeList;
    }

    public PlacementRecord findActivePlacementByStudentNo(String studentNo) {
        for (PlacementRecord r : placements) {
            if (r.isActive() && r.getStudentNo().equalsIgnoreCase(studentNo.trim())) {
                return r;
            }
        }
        return null;
    }
}