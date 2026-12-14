package com.yurt.pattern.strategy;

import com.yurt.contract.SearchStrategy;
import com.yurt.model.AbstractRoom;

import java.util.List;

/**
 * Strategy Tasarım Deseni Bağlamı: Oda arama stratejilerini çalışma zamanında dinamik olarak değiştirir.
 */
public class RoomSearchContext {

    private SearchStrategy<AbstractRoom> strategy;

    public RoomSearchContext() {
        this.strategy = new SearchByRoomNoStrategy();
    }

    public RoomSearchContext(SearchStrategy<AbstractRoom> strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(SearchStrategy<AbstractRoom> strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Arama stratejisi null olamaz.");
        }
        this.strategy = strategy;
    }

    public SearchStrategy<AbstractRoom> getStrategy() {
        return strategy;
    }

    public List<AbstractRoom> executeSearch(List<AbstractRoom> rooms, String keyword) {
        if (strategy == null) {
            throw new IllegalStateException("Arama stratejisi seçilmedi!");
        }
        return strategy.search(rooms, keyword);
    }
}
