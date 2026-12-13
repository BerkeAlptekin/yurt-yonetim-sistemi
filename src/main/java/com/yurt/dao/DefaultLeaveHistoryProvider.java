package com.yurt.dao;

import com.yurt.config.DatabaseConnection;
import com.yurt.contract.LeaveHistoryProvider;
import com.yurt.contract.LeaveHistoryRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Faz 2 köprü implementasyonu: 3. Kişinin LeaveService sınıfı Faz 3'te bağlanana kadar
 * Öğrenci Detay ekranının leave_requests tablosundan gerçek izin geçmişini okuyabilmesini sağlar.
 */
public class DefaultLeaveHistoryProvider implements LeaveHistoryProvider {

    @Override
    public List<LeaveHistoryRecord> getLeaveHistoryByStudentId(int studentId) {
        String sql = """
                SELECT id,
                       student_id,
                       start_date,
                       end_date,
                       reason,
                       status,
                       staff_note,
                       created_at
                FROM leave_requests
                WHERE student_id = ?
                ORDER BY start_date DESC, id DESC
                """;
        List<LeaveHistoryRecord> records = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        records.add(new LeaveHistoryRecord(
                                rs.getInt("id"),
                                rs.getInt("student_id"),
                                rs.getString("start_date"),
                                rs.getString("end_date"),
                                rs.getString("reason"),
                                rs.getString("status"),
                                rs.getString("staff_note"),
                                rs.getString("created_at")
                        ));
                    }
                }
            }
            return records;
        } catch (SQLException e) {
            throw new IllegalStateException("Öğrenci izin geçmişi okunurken veritabanı hatası oluştu.", e);
        }
    }
}
