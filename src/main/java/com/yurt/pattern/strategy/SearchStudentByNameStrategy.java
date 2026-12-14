package com.yurt.pattern.strategy;

import com.yurt.contract.SearchStrategy;
import com.yurt.model.StudentListItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Strategy Somut Sınıfı: Öğrencileri ad ve soyada göre filtreler.
 */
public class SearchStudentByNameStrategy implements SearchStrategy<StudentListItem> {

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
            String ad = item.getOgrenci().getAd();
            String soyad = item.getOgrenci().getSoyad();
            String adSoyad = item.getAdSoyad();
            if ((ad != null && ad.toLowerCase(TR_LOCALE).contains(needle))
                    || (soyad != null && soyad.toLowerCase(TR_LOCALE).contains(needle))
                    || (adSoyad != null && adSoyad.toLowerCase(TR_LOCALE).contains(needle))) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public String getStrategyName() {
        return "Ad / Soyada Göre";
    }

    @Override
    public String toString() {
        return getStrategyName();
    }
}
