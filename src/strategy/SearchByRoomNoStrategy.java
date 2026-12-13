package strategy;

import room.AbstractRoom;
import java.util.ArrayList;
import java.util.List;

public class SearchByRoomNoStrategy implements SearchStrategy {
    @Override
    public List<AbstractRoom> search(List<AbstractRoom> rooms, String keyword) {
        List<AbstractRoom> result = new ArrayList<>();
        for (AbstractRoom room : rooms) {
            if (room.getOdaNo().equalsIgnoreCase(keyword.trim())) {
                result.add(room);
            }
        }
        return result;
    }
}