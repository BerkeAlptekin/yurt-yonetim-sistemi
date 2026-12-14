package com.yurt.pattern.strategy;

import com.yurt.contract.SearchStrategy;
import com.yurt.model.AbstractRoom;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Strategy Somut Sınıfı: Odaları bina adı veya bina koduna göre filtreler.
 */
public class SearchByBuildingStrategy implements SearchStrategy<AbstractRoom> {

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");

    @Override
    public List<AbstractRoom> search(List<AbstractRoom> items, String keyword) {
        if (items == null) {
            return List.of();
        }
        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>(items);
        }
        String needle = keyword.trim().toLowerCase(TR_LOCALE);
        List<AbstractRoom> result = new ArrayList<>();
        for (AbstractRoom room : items) {
            boolean matchesName = room.getBina() != null && room.getBina().toLowerCase(TR_LOCALE).contains(needle);
            boolean matchesCode = room.getBinaKodu() != null && room.getBinaKodu().toLowerCase(TR_LOCALE).contains(needle);
            if (matchesName || matchesCode) {
                result.add(room);
            }
        }
        return result;
    }

    @Override
    public String getStrategyName() {
        return "Bina Bilgisine Göre";
    }

    @Override
    public String toString() {
        return getStrategyName();
    }
}
