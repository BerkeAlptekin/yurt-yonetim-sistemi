package com.yurt.pattern.strategy;

import com.yurt.contract.SearchStrategy;
import com.yurt.model.StudentListItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Strategy Somut Sınıfı: Öğrencileri aktif oda numarasına veya bina koduna göre filtreler.
 */
public class SearchStudentByRoomStrategy implements SearchStrategy<StudentListItem> {

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");

    @Override
    public List<StudentListItem> search(List<StudentListItem> items, String keyword) {
        if (items == null) {
            return List.of();
        }
        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>(items);
        }
        String needle = keyword.trim().toLowerCase(TR_LOCALE);
        List<StudentListItem> result = new ArrayList<>();
        for (StudentListItem item : items) {
            String roomNo = item.getRoomNo();
            String buildingCode = item.getBuildingCode();
            if ((roomNo != null && roomNo.toLowerCase(TR_LOCALE).contains(needle))
                    || (buildingCode != null && buildingCode.toLowerCase(TR_LOCALE).contains(needle))) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public String getStrategyName() {
        return "Oda Numarasına Göre";
    }

    @Override
    public String toString() {
        return getStrategyName();
    }
}
