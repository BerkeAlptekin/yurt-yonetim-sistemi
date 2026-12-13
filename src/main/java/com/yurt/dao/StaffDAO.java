package com.yurt.dao;

import com.yurt.config.DatabaseConnection;
import com.yurt.model.Role;
import com.yurt.model.YurtPersoneli;
import com.yurt.pattern.factory.UserCreationData;
import com.yurt.pattern.factory.UserFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Yurt personeli kayıtlarını (staff + users) okuyan veri erişim sınıfı.
 */
public class StaffDAO {

    private static final String BASE_STAFF_SELECT = """
            SELECT u.id AS user_id,
                   u.username,
                   u.email,
                   u.password_hash,
                   u.first_name,
                   u.last_name,
                   u.phone,
                   u.is_active,
                   st.id AS staff_id,
                   st.staff_no,
                   st.title
            FROM staff st
            INNER JOIN users u ON u.id = st.user_id
            """;

    public Optional<YurtPersoneli> findByUserId(int userId) {
        String sql = BASE_STAFF_SELECT + " WHERE u.id = ? LIMIT 1";
        return findSingle(sql, userId, null);
    }

    public Optional<YurtPersoneli> findByStaffNo(String staffNo) {
        if (staffNo == null || staffNo.isBlank()) {
            return Optional.empty();
        }
        String sql = BASE_STAFF_SELECT + " WHERE LOWER(st.staff_no) = LOWER(?) LIMIT 1";
        return findSingle(sql, null, staffNo.trim());
    }

    public List<YurtPersoneli> findAll() {
        String sql = BASE_STAFF_SELECT + " ORDER BY st.staff_no ASC";
        List<YurtPersoneli> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapStaff(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Personel listesi okunurken veritabanı hatası oluştu.", e);
        }
    }

    private Optional<YurtPersoneli> findSingle(String sql, Integer intParam, String strParam) {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (intParam != null) {
                    ps.setInt(1, intParam);
                } else {
                    ps.setString(1, strParam);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapStaff(rs));
                    }
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Personel kaydı okunurken veritabanı hatası oluştu.", e);
        }
    }

    private YurtPersoneli mapStaff(ResultSet rs) throws SQLException {
        return (YurtPersoneli) UserFactory.createUser(Role.YURT_PERSONELI, UserCreationData.builder()
                .id(rs.getInt("user_id"))
                .kullaniciAdi(rs.getString("username"))
                .ad(rs.getString("first_name"))
                .soyad(rs.getString("last_name"))
                .email(rs.getString("email"))
                .telefon(rs.getString("phone"))
                .sifre(rs.getString("password_hash"))
                .aktif(rs.getInt("is_active") == 1)
                .personelId(rs.getInt("staff_id"))
                .personelNo(rs.getString("staff_no"))
                .unvan(rs.getString("title"))
                .build());
    }
}
