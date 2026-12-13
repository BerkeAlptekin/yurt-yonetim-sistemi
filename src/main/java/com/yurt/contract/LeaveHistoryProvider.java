package com.yurt.contract;

import java.util.List;

/**
 * Modüller Arası Sözleşme (3. Kişi sağlar -> 1. Kişi kullanır):
 * 1. Kişinin Personel Öğrenci Detay ekranında öğrencinin izin geçmişini
 * listeleyebilmesi için 3. Kişi tarafından implemente edilecek servis arayüzü.
 */
public interface LeaveHistoryProvider {

    /**
     * Belirtilen öğrencinin (students.id) tüm aktif ve geçmiş izin taleplerini döndürür.
     */
    List<LeaveHistoryRecord> getLeaveHistoryByStudentId(int studentId);
}
