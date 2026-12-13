package com.yurt.dao;

import com.yurt.config.DatabaseConnection;
import com.yurt.model.Ogrenci;
import com.yurt.model.Role;
import com.yurt.model.StudentListItem;
import com.yurt.model.StudentProfileUpdateRequest;
import com.yurt.model.StudentRegistrationRequest;
import com.yurt.model.StudentStaffUpdateRequest;
import com.yurt.pattern.factory.UserCreationData;
import com.yurt.pattern.factory.UserFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Öğrenci CRUD, profil güncelleme, aktif oda bilgisi ile listeleme ve arama işlemlerini yönetir.
 */
public class StudentDAO {

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");

    private static final String BASE_STUDENT_SELECT = """
            SELECT u.id AS user_id,
                   u.username,
                   u.email,
                   u.password_hash,
                   u.first_name,
                   u.last_name,
                   u.phone,
                   u.is_active,
                   s.id AS student_id,
                   s.student_no,
                   s.address,
                   s.department,
                   s.emergency_contact,
                   s.enrollment_date,
                   r.id AS room_id,
                   r.room_no,
                   r.room_type,
                   r.capacity AS room_capacity,
                   b.name AS building_name,
                   b.code AS building_code
            FROM students s
            INNER JOIN users u ON u.id = s.user_id
            LEFT JOIN placements p ON p.student_id = s.id AND p.is_active = 1
            LEFT JOIN rooms r ON r.id = p.room_id
            LEFT JOIN buildings b ON b.id = r.building_id
            """;

    public List<StudentListItem> findAllWithRoom() {
        String sql = BASE_STUDENT_SELECT + " ORDER BY s.student_no ASC";
        List<StudentListItem> items = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapStudentListItem(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new IllegalStateException("Öğrenci listesi okunurken veritabanı hatası oluştu.", e);
        }
    }

    public Optional<StudentListItem> findByStudentIdWithRoom(int studentId) {
        String sql = BASE_STUDENT_SELECT + " WHERE s.id = ? LIMIT 1";
        return findSingle(sql, studentId);
    }

    public Optional<StudentListItem> findByUserIdWithRoom(int userId) {
        String sql = BASE_STUDENT_SELECT + " WHERE u.id = ? LIMIT 1";
        return findSingle(sql, userId);
    }

    /**
     * Ad, soyad, ad-soyad, öğrenci no veya aktif oda numarasına göre Türkçe harf duyarlı arama yapar.
     */
    public List<StudentListItem> searchStudents(String keyword) {
        List<StudentListItem> all = findAllWithRoom();
        if (keyword == null || keyword.isBlank()) {
            return all;
        }
        String needle = keyword.trim().toLowerCase(TR_LOCALE);
        List<StudentListItem> filtered = new ArrayList<>();
        for (StudentListItem item : all) {
            Ogrenci o = item.getOgrenci();
            if (containsIgnoreCaseTr(o.getAd(), needle)
                    || containsIgnoreCaseTr(o.getSoyad(), needle)
                    || containsIgnoreCaseTr(o.getAdSoyad(), needle)
                    || containsIgnoreCaseTr(o.getOgrenciNo(), needle)
                    || containsIgnoreCaseTr(item.getRoomNo(), needle)
                    || containsIgnoreCaseTr(item.getBuildingCode(), needle)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    public boolean existsByStudentNo(String studentNo, Integer excludeStudentId) {
        if (studentNo == null || studentNo.isBlank()) {
            return false;
        }
        String sql = excludeStudentId == null
                ? "SELECT 1 FROM students WHERE LOWER(student_no) = LOWER(?) LIMIT 1"
                : "SELECT 1 FROM students WHERE LOWER(student_no) = LOWER(?) AND id <> ? LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, studentNo.trim());
                if (excludeStudentId != null) {
                    ps.setInt(2, excludeStudentId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Öğrenci numarası kontrolü sırasında veritabanı hatası oluştu.", e);
        }
    }

    public Ogrenci createStudent(StudentRegistrationRequest req, String passwordHash) {
        String insertUserSql = """
                INSERT INTO users (username, email, password_hash, first_name, last_name, phone, role, is_active)
                VALUES (?, ?, ?, ?, ?, ?, 'OGRENCI', 1)
                """;
        String insertStudentSql = """
                INSERT INTO students (user_id, student_no, address, department, emergency_contact, enrollment_date)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        String enrollmentDate = (req.getEnrollmentDate() == null || req.getEnrollmentDate().isBlank())
                ? LocalDate.now().toString()
                : req.getEnrollmentDate().trim();

        Connection conn = null;
        boolean previousAutoCommit = true;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int newUserId;
            try (PreparedStatement psUser = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, req.getUsername().trim());
                psUser.setString(2, req.getEmail().trim());
                psUser.setString(3, passwordHash);
                psUser.setString(4, req.getFirstName().trim());
                psUser.setString(5, req.getLastName().trim());
                psUser.setString(6, trimToNull(req.getPhone()));
                psUser.executeUpdate();
                newUserId = readGeneratedId(psUser, "users");
            }

            int newStudentId;
            try (PreparedStatement psStudent = conn.prepareStatement(insertStudentSql, Statement.RETURN_GENERATED_KEYS)) {
                psStudent.setInt(1, newUserId);
                psStudent.setString(2, req.getStudentNo().trim());
                psStudent.setString(3, trimToNull(req.getAddress()));
                psStudent.setString(4, trimToNull(req.getDepartment()));
                psStudent.setString(5, trimToNull(req.getEmergencyContact()));
                psStudent.setString(6, enrollmentDate);
                psStudent.executeUpdate();
                newStudentId = readGeneratedId(psStudent, "students");
            }

            conn.commit();

            return (Ogrenci) UserFactory.createUser(Role.OGRENCI, UserCreationData.builder()
                    .id(newUserId)
                    .kullaniciAdi(req.getUsername().trim())
                    .ad(req.getFirstName().trim())
                    .soyad(req.getLastName().trim())
                    .email(req.getEmail().trim())
                    .telefon(trimToNull(req.getPhone()))
                    .sifre(passwordHash)
                    .aktif(true)
                    .ogrenciId(newStudentId)
                    .ogrenciNo(req.getStudentNo().trim())
                    .adres(trimToNull(req.getAddress()))
                    .bolum(trimToNull(req.getDepartment()))
                    .acilDurumIletisim(trimToNull(req.getEmergencyContact()))
                    .kayitTarihi(enrollmentDate)
                    .build());
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new IllegalStateException("Yeni öğrenci kaydı oluşturulurken veritabanı hatası oluştu: " + e.getMessage(), e);
        } finally {
            restoreAutoCommit(conn, previousAutoCommit);
        }
    }

    public boolean updateOwnProfile(int userId, int studentId, StudentProfileUpdateRequest req) {
        String updateUserSql = "UPDATE users SET email = ?, phone = ? WHERE id = ?";
        String updateStudentSql = "UPDATE students SET address = ?, emergency_contact = ? WHERE id = ?";

        Connection conn = null;
        boolean previousAutoCommit = true;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int userRows;
            try (PreparedStatement psUser = conn.prepareStatement(updateUserSql)) {
                psUser.setString(1, req.getEmail().trim());
                psUser.setString(2, trimToNull(req.getPhone()));
                psUser.setInt(3, userId);
                userRows = psUser.executeUpdate();
            }

            int studentRows;
            try (PreparedStatement psStudent = conn.prepareStatement(updateStudentSql)) {
                psStudent.setString(1, trimToNull(req.getAddress()));
                psStudent.setString(2, trimToNull(req.getEmergencyContact()));
                psStudent.setInt(3, studentId);
                studentRows = psStudent.executeUpdate();
            }

            conn.commit();
            return userRows > 0 && studentRows > 0;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new IllegalStateException("Öğrenci profili güncellenirken veritabanı hatası oluştu.", e);
        } finally {
            restoreAutoCommit(conn, previousAutoCommit);
        }
    }

    public boolean updateStudentByStaff(int studentId, StudentStaffUpdateRequest req) {
        String findUserIdSql = "SELECT user_id FROM students WHERE id = ?";
        String updateUserSql = """
                UPDATE users
                SET first_name = ?, last_name = ?, email = ?, phone = ?, is_active = ?
                WHERE id = ?
                """;
        String updateStudentSql = """
                UPDATE students
                SET student_no = ?, address = ?, department = ?, emergency_contact = ?
                WHERE id = ?
                """;

        Connection conn = null;
        boolean previousAutoCommit = true;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            Integer userId = findUserIdForStudent(conn, findUserIdSql, studentId);
            if (userId == null) {
                return false;
            }

            previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement psUser = conn.prepareStatement(updateUserSql)) {
                psUser.setString(1, req.getFirstName().trim());
                psUser.setString(2, req.getLastName().trim());
                psUser.setString(3, req.getEmail().trim());
                psUser.setString(4, trimToNull(req.getPhone()));
                psUser.setInt(5, req.isAktif() ? 1 : 0);
                psUser.setInt(6, userId);
                psUser.executeUpdate();
            }

            try (PreparedStatement psStudent = conn.prepareStatement(updateStudentSql)) {
                psStudent.setString(1, req.getStudentNo().trim());
                psStudent.setString(2, trimToNull(req.getAddress()));
                psStudent.setString(3, trimToNull(req.getDepartment()));
                psStudent.setString(4, trimToNull(req.getEmergencyContact()));
                psStudent.setInt(5, studentId);
                psStudent.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new IllegalStateException("Öğrenci kaydı güncellenirken veritabanı hatası oluştu: " + e.getMessage(), e);
        } finally {
            restoreAutoCommit(conn, previousAutoCommit);
        }
    }

    public boolean deleteStudent(int studentId) {
        String findUserIdSql = "SELECT user_id FROM students WHERE id = ?";
        String deleteUserSql = "DELETE FROM users WHERE id = ?";

        Connection conn = null;
        boolean previousAutoCommit = true;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            Integer userId = findUserIdForStudent(conn, findUserIdSql, studentId);
            if (userId == null) {
                return false;
            }

            previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int rows;
            try (PreparedStatement ps = conn.prepareStatement(deleteUserSql)) {
                ps.setInt(1, userId);
                rows = ps.executeUpdate();
            }

            conn.commit();
            return rows > 0;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new IllegalStateException("Öğrenci silinirken veritabanı hatası oluştu.", e);
        } finally {
            restoreAutoCommit(conn, previousAutoCommit);
        }
    }

    private Optional<StudentListItem> findSingle(String sql, int idParam) {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idParam);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapStudentListItem(rs));
                    }
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Öğrenci kaydı okunurken veritabanı hatası oluştu.", e);
        }
    }

    private Integer findUserIdForStudent(Connection conn, String sql, int studentId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("user_id") : null;
            }
        }
    }

    private int readGeneratedId(PreparedStatement ps, String tableName) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
            throw new SQLException(tableName + " tablosu için üretilen anahtar alınamadı.");
        }
    }

    private StudentListItem mapStudentListItem(ResultSet rs) throws SQLException {
        Ogrenci ogrenci = (Ogrenci) UserFactory.createUser(Role.OGRENCI, UserCreationData.builder()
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
                .build());

        int rawRoomId = rs.getInt("room_id");
        Integer roomId = rs.wasNull() ? null : rawRoomId;
        int rawCapacity = rs.getInt("room_capacity");
        Integer roomCapacity = rs.wasNull() ? null : rawCapacity;

        return new StudentListItem(
                ogrenci,
                roomId,
                rs.getString("room_no"),
                rs.getString("building_name"),
                rs.getString("building_code"),
                rs.getString("room_type"),
                roomCapacity
        );
    }

    private static boolean containsIgnoreCaseTr(String source, String lowerNeedle) {
        return source != null && source.toLowerCase(TR_LOCALE).contains(lowerNeedle);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private static void restoreAutoCommit(Connection conn, boolean previousAutoCommit) {
        if (conn != null) {
            try {
                conn.setAutoCommit(previousAutoCommit);
            } catch (SQLException ignored) {
            }
        }
    }
}
