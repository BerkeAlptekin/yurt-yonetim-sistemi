package strategy;

import room.AbstractRoom;
import java.util.List;

public class RoomSearchContext {
    private SearchStrategy strategy;

    public void setStrategy(SearchStrategy strategy) {
        this.strategy = strategy;
    }

    public List<AbstractRoom> executeSearch(List<AbstractRoom> rooms, String keyword) {
        if (strategy == null) {
            throw new IllegalStateException("Arama stratejisi secilmedi!");
        }
        return strategy.search(rooms, keyword);
    }
}