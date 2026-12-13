package com.yurt.service;

import com.yurt.contract.LeaveHistoryProvider;
import com.yurt.contract.LeaveHistoryRecord;
import com.yurt.contract.SearchStrategy;
import com.yurt.dao.DefaultLeaveHistoryProvider;
import com.yurt.dao.StudentDAO;
import com.yurt.dao.UserDAO;
import com.yurt.model.Ogrenci;
import com.yurt.model.StudentDetail;
import com.yurt.model.StudentListItem;
import com.yurt.model.StudentProfileUpdateRequest;
import com.yurt.model.StudentRegistrationRequest;
import com.yurt.model.StudentStaffUpdateRequest;
import com.yurt.util.PasswordUtil;

import java.util.List;
import java.util.Objects;

/**
 * Öğrenci profil, personel öğrenci CRUD, arama ve öğrenci detay + izin geçmişi iş kurallarını yönetir.
 */
public class StudentService {

    private final StudentDAO studentDAO;
    private final UserDAO userDAO;
    private final AuthService authService;
    private final LeaveHistoryProvider leaveHistoryProvider;

    public StudentService() {
        this(new StudentDAO(), new UserDAO(), new AuthService(), new DefaultLeaveHistoryProvider());
    }

    public StudentService(AuthService authService) {
        this(new StudentDAO(), new UserDAO(), authService, new DefaultLeaveHistoryProvider());
    }

    public StudentService(
            StudentDAO studentDAO,
            UserDAO userDAO,
            AuthService authService,
            LeaveHistoryProvider leaveHistoryProvider
    ) {
        this.studentDAO = Objects.requireNonNull(studentDAO, "studentDAO null olamaz.");
        this.userDAO = Objects.requireNonNull(userDAO, "userDAO null olamaz.");
        this.authService = Objects.requireNonNull(authService, "authService null olamaz.");
        this.leaveHistoryProvider = Objects.requireNonNull(leaveHistoryProvider, "leaveHistoryProvider null olamaz.");
    }

    public StudentListItem getOwnProfile() {
        Ogrenci current = authService.requireStudent();
        return studentDAO.findByStudentIdWithRoom(current.getOgrenciId())
                .orElseThrow(() -> new ValidationException("Aktif öğrenci kaydı bulunamadı."));
    }

    public StudentListItem updateOwnProfile(StudentProfileUpdateRequest req) {
        Ogrenci current = authService.requireStudent();
        if (req == null) {
            throw new ValidationException("Profil güncelleme bilgileri boş olamaz.");
        }
        String email = requireValidEmail(req.getEmail());
        if (userDAO.existsByEmail(email, current.getId())) {
            throw new ValidationException("Bu e-posta adresi başka bir kullanıcı tarafından kullanılıyor.");
        }

        StudentProfileUpdateRequest normalized = new StudentProfileUpdateRequest(
                email,
                trimToNull(req.getPhone()),
                trimToNull(req.getAddress()),
                trimToNull(req.getEmergencyContact())
        );

        boolean updated = studentDAO.updateOwnProfile(current.getId(), current.getOgrenciId(), normalized);
        if (!updated) {
            throw new ValidationException("Öğrenci profili güncellenemedi.");
        }

        // Aktif oturumdaki Ogrenci nesnesini de güncel tut
        current.setEmail(normalized.getEmail());
        current.setTelefon(normalized.getPhone());
        current.setAdres(normalized.getAddress());
        current.setAcilDurumIletisim(normalized.getEmergencyContact());

        return getOwnProfile();
    }

    public List<StudentListItem> getAllStudents() {
        authService.requireStaff();
        return studentDAO.findAllWithRoom();
    }

    public List<StudentListItem> searchStudents(String keyword) {
        authService.requireStaff();
        return studentDAO.searchStudents(keyword);
    }

    /**
     * 2. Kişinin Strategy (SearchStrategy) deseniyle dışarıdan arama stratejisi bağlanabilmesi için.
     */
    public List<StudentListItem> searchStudents(SearchStrategy<StudentListItem> strategy, String keyword) {
        authService.requireStaff();
        if (strategy == null) {
            return studentDAO.searchStudents(keyword);
        }
        List<StudentListItem> allStudents = studentDAO.findAllWithRoom();
        return strategy.search(allStudents, keyword);
    }

    public StudentDetail getStudentDetail(int studentId) {
        authService.requireStudentSelfOrStaff(studentId);
        StudentListItem info = studentDAO.findByStudentIdWithRoom(studentId)
                .orElseThrow(() -> new ValidationException("Öğrenci kaydı bulunamadı (ID: " + studentId + ")."));
        List<LeaveHistoryRecord> leaveHistory = leaveHistoryProvider.getLeaveHistoryByStudentId(studentId);
        return new StudentDetail(info, leaveHistory);
    }

    public Ogrenci createStudent(StudentRegistrationRequest req) {
        authService.requireStaff();
        if (req == null) {
            throw new ValidationException("Öğrenci kayıt bilgileri boş olamaz.");
        }

        String username = requireNonBlank(req.getUsername(), "Kullanıcı adı");
        String email = requireValidEmail(req.getEmail());
        String plainPassword = requirePassword(req.getPlainPassword());
        String firstName = requireNonBlank(req.getFirstName(), "Ad");
        String lastName = requireNonBlank(req.getLastName(), "Soyad");
        String studentNo = requireNonBlank(req.getStudentNo(), "Öğrenci numarası");

        if (userDAO.existsByUsername(username, null)) {
            throw new ValidationException("Bu kullanıcı adı zaten kayıtlı: " + username);
        }
        if (userDAO.existsByEmail(email, null)) {
            throw new ValidationException("Bu e-posta adresi zaten kayıtlı: " + email);
        }
        if (studentDAO.existsByStudentNo(studentNo, null)) {
            throw new ValidationException("Bu öğrenci numarası zaten kayıtlı: " + studentNo);
        }

        StudentRegistrationRequest normalized = new StudentRegistrationRequest(
                username,
                email,
                plainPassword,
                firstName,
                lastName,
                trimToNull(req.getPhone()),
                studentNo,
                trimToNull(req.getAddress()),
                trimToNull(req.getDepartment()),
                trimToNull(req.getEmergencyContact()),
                trimToNull(req.getEnrollmentDate())
        );

        String hash = PasswordUtil.sha256(plainPassword);
        return studentDAO.createStudent(normalized, hash);
    }

    public StudentListItem updateStudentByStaff(int studentId, StudentStaffUpdateRequest req) {
        authService.requireStaff();
        if (req == null) {
            throw new ValidationException("Güncelleme bilgileri boş olamaz.");
        }

        StudentListItem existing = studentDAO.findByStudentIdWithRoom(studentId)
                .orElseThrow(() -> new ValidationException("Güncellenecek öğrenci bulunamadı (ID: " + studentId + ")."));

        String firstName = requireNonBlank(req.getFirstName(), "Ad");
        String lastName = requireNonBlank(req.getLastName(), "Soyad");
        String email = requireValidEmail(req.getEmail());
        String studentNo = requireNonBlank(req.getStudentNo(), "Öğrenci numarası");

        int existingUserId = existing.getOgrenci().getId();
        if (userDAO.existsByEmail(email, existingUserId)) {
            throw new ValidationException("Bu e-posta adresi başka bir kullanıcıya ait: " + email);
        }
        if (studentDAO.existsByStudentNo(studentNo, studentId)) {
            throw new ValidationException("Bu öğrenci numarası başka bir öğrenciye ait: " + studentNo);
        }

        StudentStaffUpdateRequest normalized = new StudentStaffUpdateRequest(
                firstName,
                lastName,
                email,
                trimToNull(req.getPhone()),
                studentNo,
                trimToNull(req.getAddress()),
                trimToNull(req.getDepartment()),
                trimToNull(req.getEmergencyContact()),
                req.isAktif()
        );

        boolean updated = studentDAO.updateStudentByStaff(studentId, normalized);
        if (!updated) {
            throw new ValidationException("Öğrenci kaydı güncellenemedi.");
        }
        return studentDAO.findByStudentIdWithRoom(studentId)
                .orElseThrow(() -> new ValidationException("Güncellenen öğrenci kaydı yeniden okunamadı."));
    }

    public void deleteStudent(int studentId) {
        authService.requireStaff();
        if (studentDAO.findByStudentIdWithRoom(studentId).isEmpty()) {
            throw new ValidationException("Silinecek öğrenci bulunamadı (ID: " + studentId + ").");
        }
        boolean deleted = studentDAO.deleteStudent(studentId);
        if (!deleted) {
            throw new ValidationException("Öğrenci kaydı silinemedi.");
        }
    }

    private static String requireNonBlank(String value, String fieldLabel) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldLabel + " alanı boş bırakılamaz.");
        }
        return value.trim();
    }

    private static String requireValidEmail(String email) {
        String trimmed = requireNonBlank(email, "E-posta");
        int atIndex = trimmed.indexOf('@');
        int dotIndex = trimmed.lastIndexOf('.');
        if (atIndex <= 0 || dotIndex <= atIndex + 1 || dotIndex >= trimmed.length() - 1 || trimmed.contains(" ")) {
            throw new ValidationException("Geçerli bir e-posta adresi giriniz.");
        }
        return trimmed;
    }

    private static String requirePassword(String password) {
        if (password == null || password.trim().length() < 6) {
            throw new ValidationException("Şifre en az 6 karakter olmalıdır.");
        }
        return password.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
