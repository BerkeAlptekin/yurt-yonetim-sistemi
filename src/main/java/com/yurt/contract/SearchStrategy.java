package com.yurt.contract;

import java.util.List;

/**
 * Modüller Arası Sözleşme — Strategy Tasarım Deseni (2. Kişi):
 * Öğrenci ve oda aramalarındaki farklı kriterleri (ad-soyad, öğrenci no, oda no, bina)
 * dinamik olarak değiştirebilmek için ortak strateji arayüzü.
 *
 * @param <T> Aranacak model türü (ör. Ogrenci, AbstractRoom)
 */
public interface SearchStrategy<T> {

    /**
     * Verilen kayıt listesini ilgili strateji kriterine ve arama kelimesine göre filtreler.
     */
    List<T> search(List<T> items, String keyword);

    /**
     * Arayüzdeki arama kriteri açılır listesinde (ComboBox) gösterilecek strateji adı.
     */
    String getStrategyName();
}
