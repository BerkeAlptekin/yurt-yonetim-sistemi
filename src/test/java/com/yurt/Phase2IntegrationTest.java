package com.yurt;

import com.yurt.config.DatabaseConnection;
import com.yurt.config.SessionManager;
import com.yurt.contract.SearchStrategy;
import com.yurt.dao.StaffDAO;
import com.yurt.dao.StudentDAO;
import com.yurt.dao.UserDAO;
import com.yurt.model.AbstractUser;
import com.yurt.model.Ogrenci;
import com.yurt.model.Role;
import com.yurt.model.ScreenType;
import com.yurt.model.StudentDetail;
import com.yurt.model.StudentListItem;
import com.yurt.model.StudentProfileUpdateRequest;
import com.yurt.model.StudentRegistrationRequest;
import com.yurt.model.StudentStaffUpdateRequest;
import com.yurt.model.YurtPersoneli;
import com.yurt.service.AuthException;
import com.yurt.service.AuthService;
import com.yurt.service.AuthorizationException;
import com.yurt.service.StudentService;
import com.yurt.service.ValidationException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

/**
 * Faz 2 Uçtan Uca Doğrulama Testi:
 * Çoklu kimlik girişi, rol/kayıt izolasyonu, öğrenci profil güncelleme,
 * personel öğrenci CRUD + arama + izin geçmişi entegrasyonu ve DB kalıcılığını doğrular.
 */
public class Phase2IntegrationTest {

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || args[0].isBlank()) {
            throw new IllegalArgumentException("Geçici test veritabanı yolu argüman olarak verilmelidir.");
        }
        System.setProperty("yurt.db.path", args[0]);

        DatabaseConnection db = DatabaseConnection.getInstance();
        db.initializeDatabase(true);

        UserDAO userDAO = new UserDAO();
        StudentDAO studentDAO = new StudentDAO();
        StaffDAO staffDAO = new StaffDAO();
        AuthService authService = new AuthService(userDAO);
        StudentService studentService = new StudentService(
                studentDAO,
                userDAO,
                authService,
                new com.yurt.dao.DefaultLeaveHistoryProvider()
        );

        try {
            testMultiIdentifierLogins(authService, staffDAO);
            testInvalidAndInactiveLogins(authService, userDAO);
            testRoleAndOwnershipIsolation(authService, studentService);
            testStudentSelfProfileAndPassword(authService, studentService);
            testStaffCrudSearchAndLeaveHistory(authService, studentService, userDAO);
            testPersistenceAfterConnectionRestart(authService, studentService);
        } finally {
            SessionManager.getInstance().logout();
            db.closeConnection();
        }

        System.out.println("ALL PHASE 2 INTEGRATION TESTS PASSED!");
    }

    private static void testMultiIdentifierLogins(AuthService authService, StaffDAO staffDAO) {
        // Öğrenci: kullanıcı adı, e-posta, öğrenci no
        String[] studentIdentifiers = {"ogr1", "ogr1@yurt.edu.tr", "20240001"};
        for (String id : studentIdentifiers) {
            AbstractUser user = authService.login(id, "123456");
            assertTrue(user instanceof Ogrenci, "Öğrenci girişi Ogrenci nesnesi üretmelidir: " + id);
            assertTrue(SessionManager.getInstance().hasRole(Role.OGRENCI), "Aktif rol OGRENCI olmalıdır.");
            assertTrue(SessionManager.getInstance().canAccess(ScreenType.OGRENCI_PROFIL), "Öğrenci profil ekranına erişebilmelidir.");
            assertTrue(!SessionManager.getInstance().canAccess(ScreenType.PERSONEL_OGRENCI_YONETIMI), "Öğrenci personel ekranına erişememelidir.");
            authService.logout();
        }

        // Personel: kullanıcı adı, e-posta, personel no
        String[] staffIdentifiers = {"personel1", "personel@yurt.edu.tr", "PRS-1001"};
        for (String id : staffIdentifiers) {
            AbstractUser user = authService.login(id, "123456");
            assertTrue(user instanceof YurtPersoneli, "Personel girişi YurtPersoneli nesnesi üretmelidir: " + id);
            assertTrue(SessionManager.getInstance().hasRole(Role.YURT_PERSONELI), "Aktif rol YURT_PERSONELI olmalıdır.");
            assertTrue(SessionManager.getInstance().canAccess(ScreenType.PERSONEL_OGRENCI_YONETIMI), "Personel öğrenci yönetimine erişebilmelidir.");
            authService.logout();
        }

        assertTrue(staffDAO.findByStaffNo("PRS-1001").isPresent(), "StaffDAO personel no ile kayıt bulabilmelidir.");
        assertTrue(!staffDAO.findAll().isEmpty(), "StaffDAO en az 1 personel döndürmelidir.");
        System.out.println("[PASS] Multi-identifier logins (username, email, student_no, staff_no)");
    }

    private static void testInvalidAndInactiveLogins(AuthService authService, UserDAO userDAO) {
        assertThrows(AuthException.class, () -> authService.login("ogr1", "yanlis_sifre"),
                "Yanlış şifre AuthException fırlatmalıdır.");
        assertThrows(AuthException.class, () -> authService.login("olmayan_kullanici", "123456"),
                "Olmayan kullanıcı AuthException fırlatmalıdır.");

        // Pasif hesap testi (ogr3 id=4 -> pasif yap, reddedildiğini doğrula, tekrar aktif et)
        AbstractUser ogr3 = userDAO.findByLoginIdentifier("ogr3").orElseThrow();
        userDAO.setUserActive(ogr3.getId(), false);
        try {
            assertThrows(AuthException.class, () -> authService.login("ogr3", "123456"),
                    "Pasif kullanıcı girişi AuthException fırlatmalıdır.");
        } finally {
            userDAO.setUserActive(ogr3.getId(), true);
        }
        System.out.println("[PASS] Invalid & inactive login rejection");
    }

    private static void testRoleAndOwnershipIsolation(AuthService authService, StudentService studentService) {
        authService.login("ogr1", "123456");
        try {
            StudentListItem own = studentService.getOwnProfile();
            assertTrue(own.getOgrenciId() == 1, "ogr1 kendi profilini (id=1) okuyabilmelidir.");
            assertTrue("A-BLOK / 101".equals(own.getOdaBilgisi()), "ogr1 aktif oda bilgisini görmelidir.");

            StudentDetail ownDetail = studentService.getStudentDetail(1);
            assertTrue(ownDetail.studentInfo().getOgrenciId() == 1, "ogr1 kendi detayını okuyabilmelidir.");

            assertThrows(AuthorizationException.class, () -> studentService.getStudentDetail(2),
                    "ogr1 başka öğrencinin (id=2) detayına erişememelidir.");
            assertThrows(AuthorizationException.class, studentService::getAllStudents,
                    "Öğrenci tüm öğrenci listesine erişememelidir.");
            assertThrows(AuthorizationException.class, () -> studentService.createStudent(null),
                    "Öğrenci yeni kayıt oluşturamamalıdır.");
            assertThrows(AuthorizationException.class, () -> studentService.updateStudentByStaff(2, null),
                    "Öğrenci personel güncellemesi yapamamalıdır.");
            assertThrows(AuthorizationException.class, () -> studentService.deleteStudent(2),
                    "Öğrenci başka öğrenciyi silememelidir.");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] Role & student ownership isolation");
    }

    private static void testStudentSelfProfileAndPassword(AuthService authService, StudentService studentService) {
        authService.login("ogr2", "123456");
        try {
            // Başka kullanıcı e-postasıyla güncelleme reddedilmeli
            assertThrows(ValidationException.class, () -> studentService.updateOwnProfile(
                    new StudentProfileUpdateRequest("ogr1@yurt.edu.tr", "05550000000", "Bursa", "05559998877")
            ), "Çakışan e-posta ValidationException fırlatmalıdır.");

            StudentListItem updated = studentService.updateOwnProfile(
                    new StudentProfileUpdateRequest("ogr2.yeni@yurt.edu.tr", "05553339988", "Bursa / Osmangazi", "05559002299")
            );
            assertTrue("ogr2.yeni@yurt.edu.tr".equals(updated.getEmail()), "Yeni e-posta kaydedilmelidir.");
            assertTrue("05553339988".equals(updated.getTelefon()), "Yeni telefon kaydedilmelidir.");

            authService.changeOwnPassword("123456", "yeni123");
            authService.logout();

            // Yeni şifre ile giriş ve geri eski şifreye döndürme
            authService.login("ogr2.yeni@yurt.edu.tr", "yeni123");
            authService.changeOwnPassword("yeni123", "123456");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] Student self profile update & password change");
    }

    private static void testStaffCrudSearchAndLeaveHistory(
            AuthService authService,
            StudentService studentService,
            UserDAO userDAO
    ) throws Exception {
        authService.login("personel1", "123456");
        try {
            List<StudentListItem> all = studentService.getAllStudents();
            assertTrue(all.size() == 3, "Başlangıçta 3 seed öğrencisi olmalıdır.");

            assertTrue(studentService.searchStudents("Zeynep").size() == 1, "Ad ile arama Zeynep'i bulmalıdır.");
            assertTrue(studentService.searchStudents("Demir").size() == 1, "Soyad ile arama Demir'i bulmalıdır.");
            assertTrue(studentService.searchStudents("şahin").size() == 1, "Türkçe küçük harf araması Şahin'i bulmalıdır.");
            assertTrue(studentService.searchStudents("20240003").size() == 1, "Öğrenci no ile arama ogr3'ü bulmalıdır.");
            assertTrue(studentService.searchStudents("101").size() == 2, "Oda no 101 araması 2 öğrenci döndürmelidir.");

            // Strategy sözleşmesi üzerinden arama
            SearchStrategy<StudentListItem> roomOnlyStrategy = new SearchStrategy<>() {
                @Override
                public List<StudentListItem> search(List<StudentListItem> items, String keyword) {
                    return items.stream()
                            .filter(i -> keyword.equals(i.getRoomNo()))
                            .toList();
                }

                @Override
                public String getStrategyName() {
                    return "Oda No Test Stratejisi";
                }
            };
            assertTrue(studentService.searchStudents(roomOnlyStrategy, "101").size() == 2,
                    "SearchStrategy entegrasyonu oda 101 için 2 kayıt döndürmelidir.");

            // LeaveHistoryProvider entegrasyonu (ogr1 -> 1 onaylı izin kaydı)
            StudentDetail ogr1Detail = studentService.getStudentDetail(1);
            assertTrue(ogr1Detail.leaveHistory().size() == 1, "ogr1 için 1 izin kaydı gelmelidir.");
            assertTrue("Aile ziyareti".equals(ogr1Detail.leaveHistory().get(0).reason()),
                    "İzin nedeni 'Aile ziyareti' olmalıdır.");

            // Yeni öğrenci ekleme (users + students atomic transaction)
            Ogrenci created = studentService.createStudent(new StudentRegistrationRequest(
                    "ogr4",
                    "ogr4@yurt.edu.tr",
                    "sifre456",
                    "Can",
                    "Öztürk",
                    "05556667788",
                    "20240004",
                    "Edirne / Merkez",
                    "Yazılım Mühendisliği",
                    "05550001122",
                    null
            ));
            assertTrue(created.getOgrenciId() > 0 && created.getId() > 0, "Yeni öğrenci ID üretilmelidir.");

            // Aynı öğrenci numarasıyla ekleme reddedilmeli ve users tablosunda yetim kayıt kalmamalı
            int userCountBefore = countUsers();
            assertThrows(ValidationException.class, () -> studentService.createStudent(new StudentRegistrationRequest(
                    "ogr5",
                    "ogr5@yurt.edu.tr",
                    "sifre789",
                    "Deniz",
                    "Aydın",
                    null,
                    "20240004",
                    null,
                    null,
                    null,
                    null
            )), "Tekrarlı student_no ValidationException fırlatmalıdır.");
            int userCountAfter = countUsers();
            assertTrue(userCountBefore == userCountAfter, "Başarısız kayıt sonrası yetim users satırı kalmamalıdır.");

            // Güncelleme
            StudentListItem updatedOgr4 = studentService.updateStudentByStaff(
                    created.getOgrenciId(),
                    new StudentStaffUpdateRequest(
                            "Caner",
                            "Öztürk",
                            "caner@yurt.edu.tr",
                            "05556667799",
                            "20240004",
                            "Kırklareli / Merkez",
                            "Bilgisayar Mühendisliği",
                            "05550001133",
                            true
                    )
            );
            assertTrue("Caner Öztürk".equals(updatedOgr4.getAdSoyad()), "Personel güncellemesi ad alanını değiştirmelidir.");

            // Yeni öğrencinin öğrenci numarası ile giriş yapabilmesi
            authService.logout();
            AbstractUser loggedInOgr4 = authService.login("20240004", "sifre456");
            assertTrue("Caner Öztürk".equals(loggedInOgr4.getAdSoyad()), "Yeni eklenen öğrenci giriş yapabilmelidir.");
            authService.logout();

            // Personel ile tekrar giriş yapıp ogr4'ü sil (ve sonra ogr3'e kalıcılık testi için güncel bir kayıt bırak)
            authService.login("personel1", "123456");
            studentService.deleteStudent(created.getOgrenciId());
            assertTrue(userDAO.findByLoginIdentifier("20240004").isEmpty(), "Silinen öğrenci artık bulunamamalıdır.");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] Staff student CRUD, Turkish search, SearchStrategy & LeaveHistoryProvider integration");
    }

    private static void testPersistenceAfterConnectionRestart(AuthService authService, StudentService studentService) {
        DatabaseConnection.getInstance().closeConnection();

        authService.login("ogr2.yeni@yurt.edu.tr", "123456");
        try {
            StudentListItem persisted = studentService.getOwnProfile();
            assertTrue("Bursa / Osmangazi".equals(persisted.getOgrenci().getAdres()),
                    "Bağlantı kapatılıp açıldıktan sonra adres güncellemesi kalıcı olmalıdır.");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] Persistence across DatabaseConnection close & reopen");
    }

    private static int countUsers() throws Exception {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expected, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expected.isInstance(t)) {
                return;
            }
            throw new AssertionError("FAILED: " + message + " (Beklenen: " + expected.getSimpleName()
                    + ", Gelen: " + t.getClass().getSimpleName() + ": " + t.getMessage() + ")");
        }
        throw new AssertionError("FAILED: " + message + " (Hiç istisna fırlatılmadı)");
    }
}
