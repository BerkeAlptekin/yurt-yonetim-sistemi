package com.yurt.dao;

import com.yurt.config.DatabaseConnection;
import com.yurt.model.AbstractUser;
import com.yurt.pattern.factory.UserCreationData;
import com.yurt.pattern.factory.UserFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * users tablosu üzerinden kimlik doğrulama ve ortak kullanıcı sorgularını yönetir.
 */
public class UserDAO {

    private static final String BASE_USER_SELECT = """
            SELECT u.id AS user_id,
                   u.username,
                   u.email,
                   u.password_hash,
                   u.first_name,
                   u.last_name,
                   u.phone,
                   u.role,
                   u.is_active,
                   s.id AS student_id,
                   s.student_no,
                   s.address,
                   s.department,
                   s.emergency_contact,
                   s.enrollment_date,
                   st.id AS staff_id,
                   st.staff_no,
                   st.title
            FROM users u
            LEFT JOIN students s ON s.user_id = u.id
            LEFT JOIN staff st ON st.user_id = u.id
            """;

    public Optional<AbstractUser> findByLoginIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        String trimmed = identifier.trim();
        String sql = BASE_USER_SELECT + """
                WHERE LOWER(u.username) = LOWER(?)
                   OR LOWER(u.email) = LOWER(?)
                   OR LOWER(s.student_no) = LOWER(?)
                   OR LOWER(st.staff_no) = LOWER(?)
                LIMIT 1
                """;
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, trimmed);
                ps.setString(2, trimmed);
                ps.setString(3, trimmed);
                ps.setString(4, trimmed);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapAbstractUser(rs));
                    }
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Kullanıcı giriş sorgusu sırasında veritabanı hatası oluştu.", e);
        }
    }

    public Optional<AbstractUser> findById(int userId) {
        String sql = BASE_USER_SELECT + " WHERE u.id = ? LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapAbstractUser(rs));
                    }
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Kullanıcı bilgisi okunurken veritabanı hatası oluştu.", e);
        }
    }

    public boolean existsByUsername(String username, Integer excludeUserId) {
        return existsByField("username", username, excludeUserId);
    }

    public boolean existsByEmail(String email, Integer excludeUserId) {
        return existsByField("email", email, excludeUserId);
    }

    public void updatePasswordHash(int userId, String newPasswordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, newPasswordHash);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Şifre güncellenirken veritabanı hatası oluştu.", e);
        }
    }

    public void setUserActive(int userId, boolean active) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, active ? 1 : 0);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Kullanıcı aktiflik durumu güncellenirken veritabanı hatası oluştu.", e);
        }
    }

    private boolean existsByField(String column, String value, Integer excludeUserId) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String sql = excludeUserId == null
                ? "SELECT 1 FROM users WHERE LOWER(" + column + ") = LOWER(?) LIMIT 1"
                : "SELECT 1 FROM users WHERE LOWER(" + column + ") = LOWER(?) AND id <> ? LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, value.trim());
                if (excludeUserId != null) {
                    ps.setInt(2, excludeUserId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Tekillik kontrolü sırasında veritabanı hatası oluştu.", e);
        }
    }

    private AbstractUser mapAbstractUser(ResultSet rs) throws SQLException {
        String roleCode = rs.getString("role");
        UserCreationData data = UserCreationData.builder()
                .id(rs.getInt("user_id"))
                .kullaniciAdi(rs.getString("username"))
                .ad(rs.getString("first_name"))
                .soyad(rs.getString("last_name"))
                .email(rs.getString("email"))
                .telefon(rs.getString("phone"))
                .sifre(rs.getString("password_hash"))
                .aktif(rs.getInt("is_active") == 1)
                .ogrenciId(rs.getInt("student_id"))
                .ogrenciNo(rs.getString("student_no"))
                .adres(rs.getString("address"))
                .bolum(rs.getString("department"))
                .acilDurumIletisim(rs.getString("emergency_contact"))
                .kayitTarihi(rs.getString("enrollment_date"))
                .personelId(rs.getInt("staff_id"))
                .personelNo(rs.getString("staff_no"))
                .unvan(rs.getString("title"))
                .build();
        return UserFactory.createUser(roleCode, data);
    }
}
