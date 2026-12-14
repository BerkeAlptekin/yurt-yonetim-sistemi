package com.yurt.dao;

import com.yurt.config.DatabaseConnection;
import com.yurt.model.AbstractRoom;
import com.yurt.model.OzelOda;
import com.yurt.model.PlacementRecord;
import com.yurt.model.RoommateInfo;
import com.yurt.model.StandartOda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Öğrenci-oda yerleştirme (placements) işlemleri için SQLite veri erişim sınıfı.
 */
public class PlacementDAO {

    private static final String BASE_PLACEMENT_SELECT = """
            SELECT p.id AS placement_id,
                   p.student_id,
                   p.room_id,
                   p.assigned_by_staff_id,
                   p.start_date,
                   p.end_date,
                   p.is_active AS placement_active,
                   p.notes,
                   s.student_no,
                   s.department,
                   u.first_name,
                   u.last_name,
                   r.building_id,
                   r.room_no,
                   r.room_type,
                   r.floor,
                   r.capacity,
                   r.features,
                   r.is_active AS room_active,
                   b.name AS building_name,
                   b.code AS building_code
            FROM placements p
            INNER JOIN students s ON s.id = p.student_id
            INNER JOIN users u ON u.id = s.user_id
            INNER JOIN rooms r ON r.id = p.room_id
            INNER JOIN buildings b ON b.id = r.building_id
            """;

    public List<PlacementRecord> findAllActivePlacements() {
        String sql = BASE_PLACEMENT_SELECT + " WHERE p.is_active = 1 ORDER BY b.code ASC, r.room_no ASC, s.student_no ASC";
        return queryList(sql, null);
    }

    public List<PlacementRecord> findActivePlacementsByRoomId(int roomId) {
        String sql = BASE_PLACEMENT_SELECT + " WHERE p.is_active = 1 AND p.room_id = ? ORDER BY s.student_no ASC";
        return queryList(sql, roomId);
    }

    public Optional<PlacementRecord> findActivePlacementByStudentId(int studentId) {
        String sql = BASE_PLACEMENT_SELECT + " WHERE p.is_active = 1 AND p.student_id = ? LIMIT 1";
        List<PlacementRecord> results = queryList(sql, studentId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<PlacementRecord> findById(int placementId) {
        String sql = BASE_PLACEMENT_SELECT + " WHERE p.id = ? LIMIT 1";
        List<PlacementRecord> results = queryList(sql, placementId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public int countActiveOccupantsByRoomId(int roomId) {
        String sql = "SELECT COUNT(*) FROM placements WHERE room_id = ? AND is_active = 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, roomId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Oda doluluk sayısı okunurken hata oluştu.", e);
        }
    }

    public List<RoommateInfo> findRoommatesByRoomId(int roomId) {
        String sql = """
                SELECT s.student_no, u.first_name, u.last_name, s.department
                FROM placements p
                INNER JOIN students s ON s.id = p.student_id
                INNER JOIN users u ON u.id = s.user_id
                WHERE p.room_id = ? AND p.is_active = 1
                ORDER BY s.student_no ASC
                """;
        List<RoommateInfo> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, roomId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String fullName = (rs.getString("first_name") + " " + rs.getString("last_name")).trim();
                        String dept = rs.getString("department");
                        list.add(new RoommateInfo(rs.getString("student_no"), fullName, dept == null ? "-" : dept));
                    }
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Oda arkadaşları okunurken hata oluştu.", e);
        }
    }

    public PlacementRecord createPlacement(
            int studentId,
            int roomId,
            Integer assignedByStaffId,
            String startDate,
            String notes
    ) {
        String sql = """
                INSERT INTO placements (student_id, room_id, assigned_by_staff_id, start_date, is_active, notes)
                VALUES (?, ?, ?, ?, 1, ?)
                """;
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, studentId);
                ps.setInt(2, roomId);
                if (assignedByStaffId != null) {
                    ps.setInt(3, assignedByStaffId);
                } else {
                    ps.setNull(3, Types.INTEGER);
                }
                ps.setString(4, startDate);
                ps.setString(5, trimToNull(notes));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        return findById(id)
                                .orElseThrow(() -> new SQLException("Oluşturulan yerleştirme okunamadı."));
                    }
                    throw new SQLException("placements için üretilen anahtar alınamadı.");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Yerleştirme kaydedilirken hata oluştu: " + e.getMessage(), e);
        }
    }

    public PlacementRecord changeRoomTransaction(
            int oldPlacementId,
            int studentId,
            int newRoomId,
            Integer assignedByStaffId,
            String changeDate,
            String notes
    ) {
        String closeSql = "UPDATE placements SET is_active = 0, end_date = ? WHERE id = ? AND is_active = 1";
        String insertSql = """
                INSERT INTO placements (student_id, room_id, assigned_by_staff_id, start_date, is_active, notes)
                VALUES (?, ?, ?, ?, 1, ?)
                """;

        Connection conn = null;
        boolean previousAutoCommit = true;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement closePs = conn.prepareStatement(closeSql)) {
                closePs.setString(1, changeDate);
                closePs.setInt(2, oldPlacementId);
                int closed = closePs.executeUpdate();
                if (closed == 0) {
                    throw new SQLException("Kapatılacak aktif yerleştirme kaydı bulunamadı.");
                }
            }

            int newId;
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertPs.setInt(1, studentId);
                insertPs.setInt(2, newRoomId);
                if (assignedByStaffId != null) {
                    insertPs.setInt(3, assignedByStaffId);
                } else {
                    insertPs.setNull(3, Types.INTEGER);
                }
                insertPs.setString(4, changeDate);
                insertPs.setString(5, trimToNull(notes));
                insertPs.executeUpdate();
                try (ResultSet keys = insertPs.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Yeni yerleştirme anahtarı alınamadı.");
                    }
                    newId = keys.getInt(1);
                }
            }

            conn.commit();
            return findById(newId)
                    .orElseThrow(() -> new SQLException("Yeni yerleştirme okunamadı."));
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new IllegalStateException("Oda değişikliği transaction sırasında başarısız oldu: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public boolean endPlacement(int placementId, String endDate) {
        String sql = "UPDATE placements SET is_active = 0, end_date = ? WHERE id = ? AND is_active = 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, endDate);
                ps.setInt(2, placementId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Yerleştirme sonlandırılırken hata oluştu: " + e.getMessage(), e);
        }
    }

    private List<PlacementRecord> queryList(String sql, Integer param) {
        List<PlacementRecord> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (param != null) {
                    ps.setInt(1, param);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapPlacementRecord(rs));
                    }
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Yerleştirme kayıtları okunurken hata oluştu.", e);
        }
    }

    private PlacementRecord mapPlacementRecord(ResultSet rs) throws SQLException {
        int roomId = rs.getInt("room_id");
        int buildingId = rs.getInt("building_id");
        String roomNo = rs.getString("room_no");
        String roomType = rs.getString("room_type");
        int floor = rs.getInt("floor");
        int capacity = rs.getInt("capacity");
        String features = rs.getString("features");
        boolean roomActive = rs.getInt("room_active") == 1;
        String buildingName = rs.getString("building_name");
        String buildingCode = rs.getString("building_code");

        AbstractRoom room = "OZEL".equalsIgnoreCase(roomType)
                ? new OzelOda(roomId, buildingId, roomNo, buildingName, buildingCode, floor, capacity, features, roomActive)
                : new StandartOda(roomId, buildingId, roomNo, buildingName, buildingCode, floor, capacity, features, roomActive);

        int rawStaff = rs.getInt("assigned_by_staff_id");
        Integer staffId = rs.wasNull() ? null : rawStaff;
        String fullName = (rs.getString("first_name") + " " + rs.getString("last_name")).trim();

        return new PlacementRecord(
                rs.getInt("placement_id"),
                rs.getInt("student_id"),
                rs.getString("student_no"),
                fullName,
                rs.getString("department"),
                room,
                staffId,
                rs.getString("start_date"),
                rs.getString("end_date"),
                rs.getInt("placement_active") == 1,
                rs.getString("notes")
        );
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
