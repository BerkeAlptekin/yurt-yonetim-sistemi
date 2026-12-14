package com.yurt;

import com.yurt.config.DatabaseConnection;
import com.yurt.config.SessionManager;
import com.yurt.dao.PlacementDAO;
import com.yurt.dao.RoomDAO;
import com.yurt.dao.StudentDAO;
import com.yurt.dao.UserDAO;
import com.yurt.model.AbstractRoom;
import com.yurt.model.LeaveRequest;
import com.yurt.model.NotificationRecord;
import com.yurt.model.PlacementRecord;
import com.yurt.model.RoommateInfo;
import com.yurt.model.StudentDetail;
import com.yurt.model.StudentListItem;
import com.yurt.pattern.facade.PlacementFacade;
import com.yurt.pattern.strategy.RoomSearchContext;
import com.yurt.pattern.strategy.SearchByBuildingStrategy;
import com.yurt.pattern.strategy.SearchByRoomNoStrategy;
import com.yurt.pattern.strategy.SearchStudentByNameStrategy;
import com.yurt.pattern.strategy.SearchStudentByNoStrategy;
import com.yurt.pattern.strategy.SearchStudentByRoomStrategy;
import com.yurt.service.AuthService;
import com.yurt.service.AuthorizationException;
import com.yurt.service.LeaveService;
import com.yurt.service.StudentService;
import com.yurt.service.ValidationException;

import java.time.LocalDate;
import java.util.List;

/**
 * Faz 3 Tam Entegrasyon ve Negatif Senaryo Testi:
 * 1., 2. ve 3. Kişi modüllerinin uçtan uca birlikte çalışmasını ve tüm iş kurallarını doğrular.
 */
public class Phase3FullIntegrationTest {

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || args[0].isBlank()) {
            throw new IllegalArgumentException("Geçici test veritabanı yolu argüman olarak verilmelidir.");
        }
        System.setProperty("yurt.db.path", args[0]);

        DatabaseConnection db = DatabaseConnection.getInstance();
        db.initializeDatabase(true);

        UserDAO userDAO = new UserDAO();
        StudentDAO studentDAO = new StudentDAO();
        RoomDAO roomDAO = new RoomDAO();
        PlacementDAO placementDAO = new PlacementDAO();
        AuthService authService = new AuthService(userDAO);
        LeaveService leaveService = new LeaveService();
        StudentService studentService = new StudentService(studentDAO, userDAO, authService, leaveService);
        PlacementFacade placementFacade = new PlacementFacade(roomDAO, placementDAO, studentDAO, authService);

        try {
            testPlacementNegativeRulesAndRoomLifecycle(authService, placementFacade);
            testStudentRoomAndRoommateIsolation(authService, placementFacade);
            testSearchStrategiesAcrossRoomsAndStudents(authService, placementFacade, studentService);
            testLeaveStateObserverAndCrossModuleDetail(authService, leaveService, studentService);
            testFullPersistenceAcrossRestart(authService, placementFacade, leaveService, studentService);
        } finally {
            SessionManager.getInstance().logout();
            db.closeConnection();
        }

        System.out.println("ALL PHASE 3 FULL INTEGRATION TESTS PASSED!");
    }

    private static void testPlacementNegativeRulesAndRoomLifecycle(
            AuthService authService,
            PlacementFacade placementFacade
    ) {
        authService.login("personel1", "123456");
        try {
            // 1. Dolu oda negatif testi (Oda 101 id=1, kapasite=2, ogr1 + ogr2 yerleşik)
            assertThrows(ValidationException.class,
                    () -> placementFacade.placeStudent(3, 1, "2026-12-14", "Dolu oda denemesi"),
                    "Kapasitesi dolu odaya (101) yeni öğrenci yerleştirilememelidir.");

            // 2. Çift aktif oda negatif testi (ogr1 zaten Oda 101'de aktif)
            assertThrows(ValidationException.class,
                    () -> placementFacade.placeStudent(1, 2, "2026-12-14", "İkinci aktif oda denemesi"),
                    "Aynı öğrenci aynı anda ikinci bir aktif odaya yerleştirilememelidir.");

            // 3. Yeni Özel Oda oluşturma (Bina 2 = B-BLOK, Oda 202, kapasite 1)
            AbstractRoom room202 = placementFacade.createRoom(
                    2, "202", "OZEL", 2, 1, "Özel Banyo, Klima"
            );
            assertTrue("Özel Oda".equals(room202.getRoomType()), "OZEL tipi OzelOda üretmelidir.");

            // 4. ogr3'ü Oda 102'ye (id=2, kapasite=1) yerleştir (%100 doluluk)
            PlacementRecord p102 = placementFacade.placeStudent(3, 2, "2026-12-14", "İlk yerleştirme");
            assertTrue("102".equals(p102.getRoom().getOdaNo()), "ogr3 Oda 102'ye yerleştirilmelidir.");
            assertTrue(placementFacade.getRoomOccupancyPercent(p102.getRoom()) == 100,
                    "Oda 102 doluluk oranı %100 olmalıdır.");

            // 5. Oda değişikliği (ogr3: 102 -> 202)
            PlacementRecord p202 = placementFacade.changeRoom(3, room202.getId(), "2026-12-15", "Özel odaya geçiş");
            assertTrue("202".equals(p202.getRoom().getOdaNo()), "ogr3 Oda 202'ye taşınmalıdır.");
            assertTrue(placementFacade.getActiveOccupantCount(2) == 0, "Eski oda 102 boşalmış olmalıdır.");
            assertTrue(placementFacade.getActiveOccupantCount(room202.getId()) == 1, "Yeni oda 202 dolu olmalıdır.");

            // 6. Aktif öğrencisi olan odanın kapasitesini düşürme ve odayı silme engellenmeli
            assertThrows(ValidationException.class,
                    () -> placementFacade.updateRoom(room202.getId(), 2, "202", "OZEL", 2, 0, "Test", true),
                    "Kapasite 0 veya aktif öğrenci sayısından küçük olamaz.");
            assertThrows(ValidationException.class,
                    () -> placementFacade.deleteRoom(room202.getId()),
                    "Aktif öğrencisi olan oda silinememelidir.");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] Full room capacity, double active room prevention & atomic room change");
    }

    private static void testStudentRoomAndRoommateIsolation(
            AuthService authService,
            PlacementFacade placementFacade
    ) {
        authService.login("ogr1", "123456");
        try {
            PlacementRecord own = placementFacade.getOwnActivePlacement().orElseThrow();
            assertTrue("101".equals(own.getRoom().getOdaNo()), "ogr1 kendi odası 101'i görmelidir.");

            List<RoommateInfo> mates = placementFacade.getOwnRoommates();
            assertTrue(mates.size() == 2, "Oda 101'de 2 oda arkadaşı kaydı (ogr1, ogr2) olmalıdır.");

            // Öğrenci personel oda/yerleştirme metodlarına erişememeli
            assertThrows(AuthorizationException.class, placementFacade::getAllRooms,
                    "Öğrenci tüm odalar yönetim listesine erişememelidir.");
            assertThrows(AuthorizationException.class,
                    () -> placementFacade.placeStudent(3, 2, "2026-12-14", "Yetkisiz"),
                    "Öğrenci yerleştirme yapamamalıdır.");
            assertThrows(AuthorizationException.class,
                    () -> placementFacade.createRoom(1, "999", "STANDART", 1, 2, null),
                    "Öğrenci yeni oda oluşturamamalıdır.");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] Student own room, roommates basic info & staff-only guard");
    }

    private static void testSearchStrategiesAcrossRoomsAndStudents(
            AuthService authService,
            PlacementFacade placementFacade,
            StudentService studentService
    ) {
        authService.login("personel1", "123456");
        try {
            List<AbstractRoom> byNo = placementFacade.searchRooms(new SearchByRoomNoStrategy(), "101");
            assertTrue(byNo.size() == 1 && "101".equals(byNo.get(0).getOdaNo()),
                    "SearchByRoomNoStrategy oda 101'i bulmalıdır.");

            List<AbstractRoom> byBldg = placementFacade.searchRooms(new SearchByBuildingStrategy(), "B-BLOK");
            assertTrue(byBldg.size() == 2, "B-BLOK içinde 201 ve 202 olmak üzere 2 oda olmalıdır.");

            RoomSearchContext ctx = new RoomSearchContext(new SearchByBuildingStrategy());
            assertTrue(ctx.executeSearch(placementFacade.getAllRooms(), "Merkez").size() == 2,
                    "RoomSearchContext dinamik stratejiyle A-BLOK'taki 2 odayı bulmalıdır.");

            List<StudentListItem> sByName = studentService.searchStudents(new SearchStudentByNameStrategy(), "Zeynep");
            assertTrue(sByName.size() == 1, "SearchStudentByNameStrategy Zeynep'i bulmalıdır.");

            List<StudentListItem> sByNo = studentService.searchStudents(new SearchStudentByNoStrategy(), "20240003");
            assertTrue(sByNo.size() == 1, "SearchStudentByNoStrategy 20240003'ü bulmalıdır.");

            List<StudentListItem> sByRoom = studentService.searchStudents(new SearchStudentByRoomStrategy(), "101");
            assertTrue(sByRoom.size() == 2, "SearchStudentByRoomStrategy Oda 101'deki 2 öğrenciyi bulmalıdır.");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] Strategy pattern (Room & Student search strategies)");
    }

    private static void testLeaveStateObserverAndCrossModuleDetail(
            AuthService authService,
            LeaveService leaveService,
            StudentService studentService
    ) {
        // 1. Öğrenci ters tarih ile izin oluşturamamalı, geçerli talebi gönderebilmeli
        authService.login("ogr3", "123456");
        try {
            assertThrows(IllegalArgumentException.class,
                    () -> leaveService.submitLeaveRequest(
                            LocalDate.of(2026, 12, 25),
                            LocalDate.of(2026, 12, 20),
                            "Ters tarih testi"
                    ),
                    "Başlangıç tarihi bitiş tarihinden sonra olamaz.");

            boolean created = leaveService.submitLeaveRequest(
                    LocalDate.of(2026, 12, 22),
                    LocalDate.of(2026, 12, 24),
                    "Kış tatili memleket ziyareti"
            );
            assertTrue(created, "Geçerli izin talebi kaydedilmelidir.");
        } finally {
            authService.logout();
        }

        // 2. Personel talebi onaylar -> State geçişi + Observer veritabanı bildirimi + çift onay engeli
        authService.login("personel1", "123456");
        int ogr3RequestId;
        try {
            LeaveRequest target = leaveService.getAllLeaveRequests().stream()
                    .filter(r -> r.getStudentId() == 3 && "BEKLEMEDE".equals(r.getStatus()))
                    .findFirst()
                    .orElseThrow();
            ogr3RequestId = target.getId();

            assertTrue(leaveService.approveLeaveRequest(ogr3RequestId, "İyi tatiller."),
                    "Personel bekleyen izni onaylayabilmelidir.");

            // Onaylanmış talebe tekrar onay/red State tarafından engellenmelidir
            assertThrows(IllegalStateException.class,
                    () -> leaveService.approveLeaveRequest(ogr3RequestId, "Tekrar onay"),
                    "ApprovedState ikinci onaya izin vermemelidir.");
            assertThrows(IllegalStateException.class,
                    () -> leaveService.rejectLeaveRequest(ogr3RequestId, "Sonradan red"),
                    "ApprovedState onaylı talebin reddine izin vermemelidir.");

            // Çapraz modül kontrolü: 1. Kişi StudentService -> 3. Kişi LeaveService (LeaveHistoryProvider)
            StudentDetail detail = studentService.getStudentDetail(3);
            assertTrue(detail.leaveHistory().size() == 1
                            && "ONAYLANDI".equals(detail.leaveHistory().get(0).status()),
                    "StudentDetail, LeaveService üzerinden onaylı izin geçmişini göstermelidir.");

            // Tarih aralığı raporu ve negatif tarih aralığı testi
            List<LeaveRequest> report = leaveService.getLeaveReport(
                    LocalDate.of(2026, 12, 20),
                    LocalDate.of(2026, 12, 26)
            );
            assertTrue(report.stream().anyMatch(r -> r.getId() == ogr3RequestId),
                    "Tarih aralığı raporu onaylanan izni içermelidir.");

            assertThrows(IllegalArgumentException.class,
                    () -> leaveService.getLeaveReport(LocalDate.of(2026, 12, 26), LocalDate.of(2026, 12, 20)),
                    "Rapor tarih aralığında başlangıç > bitiş engellenmelidir.");
        } finally {
            authService.logout();
        }

        // 3. Öğrenci Observer tarafından DB'ye kaydedilen bildirimi görebilmeli
        authService.login("ogr3", "123456");
        try {
            List<NotificationRecord> notifications = leaveService.getMyNotifications();
            assertTrue(!notifications.isEmpty(),
                    "DatabaseNotificationObserver öğrenciye DB bildirimi kaydetmiş olmalıdır.");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] State transitions, Observer DB notification, reverse-date guard & cross-module LeaveHistoryProvider");
    }

    private static void testFullPersistenceAcrossRestart(
            AuthService authService,
            PlacementFacade placementFacade,
            LeaveService leaveService,
            StudentService studentService
    ) {
        DatabaseConnection.getInstance().closeConnection();

        authService.login("ogr3", "123456");
        try {
            PlacementRecord persistedRoom = placementFacade.getOwnActivePlacement().orElseThrow();
            assertTrue("202".equals(persistedRoom.getRoom().getOdaNo()),
                    "Oda değişikliği (Oda 202) kapat-aç sonrası kalıcı olmalıdır.");

            StudentDetail detail = studentService.getStudentDetail(3);
            assertTrue("ONAYLANDI".equals(detail.leaveHistory().get(0).status()),
                    "İzin kararı kapat-aç sonrası kalıcı olmalıdır.");
            assertTrue(!leaveService.getMyNotifications().isEmpty(),
                    "Bildirim kaydı kapat-aç sonrası kalıcı olmalıdır.");
        } finally {
            authService.logout();
        }
        System.out.println("[PASS] End-to-end SQLite persistence across connection close & reopen");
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
