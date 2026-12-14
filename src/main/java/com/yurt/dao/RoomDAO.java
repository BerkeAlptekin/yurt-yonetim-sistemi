package com.yurt.dao;

import com.yurt.config.DatabaseConnection;
import com.yurt.model.AbstractRoom;
import com.yurt.model.Building;
import com.yurt.model.OzelOda;
import com.yurt.model.StandartOda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Bina (buildings) ve oda (rooms) tabloları için SQLite veri erişim sınıfı.
 * Okunan her oda kaydını room_type değerine göre StandartOda veya OzelOda olarak üretir.
 */
public class RoomDAO {

    private static final String BASE_ROOM_SELECT = """
            SELECT r.id,
                   r.building_id,
                   r.room_no,
                   r.room_type,
                   r.floor,
                   r.capacity,
                   r.features,
                   r.is_active,
                   b.name AS building_name,
                   b.code AS building_code
            FROM rooms r
            INNER JOIN buildings b ON b.id = r.building_id
            """;

    public List<Building> findAllBuildings() {
        String sql = "SELECT id, name, code, address, floor_count FROM buildings ORDER BY code ASC";
        List<Building> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBuilding(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Bina listesi okunurken veritabanı hatası oluştu.", e);
        }
    }

    public Optional<Building> findBuildingById(int buildingId) {
        String sql = "SELECT id, name, code, address, floor_count FROM buildings WHERE id = ? LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, buildingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapBuilding(rs));
                    }
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Bina bilgisi okunurken veritabanı hatası oluştu.", e);
        }
    }

    public Building createBuilding(String name, String code, String address, int floorCount) {
        String sql = "INSERT INTO buildings (name, code, address, floor_count) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name.trim());
                ps.setString(2, code.trim());
                ps.setString(3, trimToNull(address));
                ps.setInt(4, floorCount);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return new Building(keys.getInt(1), name.trim(), code.trim(), trimToNull(address), floorCount);
                    }
                    throw new SQLException("buildings için üretilen anahtar alınamadı.");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Bina oluşturulurken veritabanı hatası oluştu: " + e.getMessage(), e);
        }
    }

    public List<AbstractRoom> findAllRooms() {
        String sql = BASE_ROOM_SELECT + " ORDER BY b.code ASC, r.room_no ASC";
        List<AbstractRoom> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRoom(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Oda listesi okunurken veritabanı hatası oluştu.", e);
        }
    }

    public Optional<AbstractRoom> findById(int roomId) {
        String sql = BASE_ROOM_SELECT + " WHERE r.id = ? LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, roomId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRoom(rs));
                    }
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Oda bilgisi okunurken veritabanı hatası oluştu.", e);
        }
    }

    public boolean existsByBuildingAndRoomNo(int buildingId, String roomNo, Integer excludeRoomId) {
        if (roomNo == null || roomNo.isBlank()) {
            return false;
        }
        String sql = excludeRoomId == null
                ? "SELECT 1 FROM rooms WHERE building_id = ? AND LOWER(room_no) = LOWER(?) LIMIT 1"
                : "SELECT 1 FROM rooms WHERE building_id = ? AND LOWER(room_no) = LOWER(?) AND id <> ? LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, buildingId);
                ps.setString(2, roomNo.trim());
                if (excludeRoomId != null) {
                    ps.setInt(3, excludeRoomId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Oda numarası tekillik kontrolünde hata oluştu.", e);
        }
    }

    public AbstractRoom createRoom(
            int buildingId,
            String roomNo,
            String roomTypeCode,
            int floor,
            int capacity,
            String features
    ) {
        String sql = """
                INSERT INTO rooms (building_id, room_no, room_type, floor, capacity, features, is_active)
                VALUES (?, ?, ?, ?, ?, ?, 1)
                """;
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, buildingId);
                ps.setString(2, roomNo.trim());
                ps.setString(3, roomTypeCode.trim().toUpperCase());
                ps.setInt(4, floor);
                ps.setInt(5, capacity);
                ps.setString(6, trimToNull(features));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        return findById(id)
                                .orElseThrow(() -> new SQLException("Oluşturulan oda okunamadı."));
                    }
                    throw new SQLException("rooms için üretilen anahtar alınamadı.");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Oda oluşturulurken veritabanı hatası oluştu: " + e.getMessage(), e);
        }
    }

    public boolean updateRoom(
            int roomId,
            int buildingId,
            String roomNo,
            String roomTypeCode,
            int floor,
            int capacity,
            String features,
            boolean active
    ) {
        String sql = """
                UPDATE rooms
                SET building_id = ?, room_no = ?, room_type = ?, floor = ?, capacity = ?, features = ?, is_active = ?
                WHERE id = ?
                """;
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, buildingId);
                ps.setString(2, roomNo.trim());
                ps.setString(3, roomTypeCode.trim().toUpperCase());
                ps.setInt(4, floor);
                ps.setInt(5, capacity);
                ps.setString(6, trimToNull(features));
                ps.setInt(7, active ? 1 : 0);
                ps.setInt(8, roomId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Oda güncellenirken veritabanı hatası oluştu: " + e.getMessage(), e);
        }
    }

    public boolean deleteRoom(int roomId) throws SQLException {
        String sql = "DELETE FROM rooms WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        }
    }

    static AbstractRoom mapRoom(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int buildingId = rs.getInt("building_id");
        String roomNo = rs.getString("room_no");
        String roomType = rs.getString("room_type");
        int floor = rs.getInt("floor");
        int capacity = rs.getInt("capacity");
        String features = rs.getString("features");
        boolean active = rs.getInt("is_active") == 1;
        String buildingName = rs.getString("building_name");
        String buildingCode = rs.getString("building_code");

        if ("OZEL".equalsIgnoreCase(roomType)) {
            return new OzelOda(id, buildingId, roomNo, buildingName, buildingCode, floor, capacity, features, active);
        }
        return new StandartOda(id, buildingId, roomNo, buildingName, buildingCode, floor, capacity, features, active);
    }

    private static Building mapBuilding(ResultSet rs) throws SQLException {
        return new Building(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("code"),
                rs.getString("address"),
                rs.getInt("floor_count")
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
