package com.yurt.model;

import com.yurt.contract.LeaveHistoryRecord;

import java.util.List;
import java.util.Objects;

/**
 * Öğrenci detay ekranında öğrenci/oda bilgisi ile izin geçmişini birlikte taşıyan immutable model.
 */
public record StudentDetail(
        StudentListItem studentInfo,
        List<LeaveHistoryRecord> leaveHistory
) {
    public StudentDetail {
        Objects.requireNonNull(studentInfo, "studentInfo null olamaz.");
        leaveHistory = leaveHistory == null ? List.of() : List.copyOf(leaveHistory);
    }
}
