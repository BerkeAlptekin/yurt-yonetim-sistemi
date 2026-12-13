package com.yurt.contract;

/**
 * Modüller Arası Sözleşme (3. Kişi -> 1. Kişi):
 * Personelin Öğrenci Detay ekranında öğrencinin izin geçmişini gösterebilmesi için
 * kullanılan hafif veri taşıma kaydı (DTO).
 */
public record LeaveHistoryRecord(
        int id,
        int studentId,
        String startDate,
        String endDate,
        String reason,
        String status,
        String staffNote,
        String createdAt
) {
}
