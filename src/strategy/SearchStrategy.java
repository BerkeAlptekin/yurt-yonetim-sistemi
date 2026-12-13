package strategy;

import room.AbstractRoom;
import java.util.List;

public interface SearchStrategy {
    List<AbstractRoom> search(List<AbstractRoom> rooms, String keyword);
}