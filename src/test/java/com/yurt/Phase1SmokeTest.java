package com.yurt;

import com.yurt.config.DatabaseConnection;
import com.yurt.config.SessionManager;
import com.yurt.model.AbstractUser;
import com.yurt.model.Ogrenci;
import com.yurt.model.Role;
import com.yurt.model.ScreenType;
import com.yurt.model.YurtPersoneli;
import com.yurt.pattern.factory.UserCreationData;
import com.yurt.pattern.factory.UserFactory;
import com.yurt.util.PasswordUtil;

/**
 * Faz 1 Çekirdek Doğrulama Testi (Saf JDK 17 — harici test çerçevesi gerektirmez).
 */
public class Phase1SmokeTest {

    private static final String SEED_HASH_123456 =
            "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";

    public static void main(String[] args) {
        testSingletons();
        testUserFactoryAndAbstractUser();
        testSessionManagerLifecycle();
        testPasswordUtil();
        System.out.println("ALL PHASE 1 JAVA SMOKE TESTS PASSED!");
    }

    private static void testSingletons() {
        DatabaseConnection db1 = DatabaseConnection.getInstance();
        DatabaseConnection db2 = DatabaseConnection.getInstance();
        assertTrue(db1 == db2, "DatabaseConnection Singleton tek örnek döndürmelidir.");

        SessionManager s1 = SessionManager.getInstance();
        SessionManager s2 = SessionManager.getInstance();
        assertTrue(s1 == s2, "SessionManager Singleton tek örnek döndürmelidir.");
        System.out.println("[PASS] Singleton identity checks");
    }

    private static void testUserFactoryAndAbstractUser() {
        UserCreationData studentData = UserCreationData.builder()
                .id(2)
                .kullaniciAdi("ogr1")
                .ad("Zeynep")
                .soyad("Kaya")
                .email("ogr1@yurt.edu.tr")
                .telefon("05552223344")
                .sifre(SEED_HASH_123456)
                .aktif(true)
                .ogrenciId(1)
                .ogrenciNo("20240001")
                .adres("İstanbul / Kadıköy")
                .bolum("Yazılım Mühendisliği")
                .build();

        AbstractUser student = UserFactory.createUser("OGRENCI", studentData);
        assertTrue(student instanceof Ogrenci, "OGRENCI rolü Ogrenci nesnesi üretmelidir.");
        assertTrue(student.getRole() == Role.OGRENCI, "Öğrenci rolü OGRENCI olmalıdır.");
        assertTrue(student.isOgrenci() && !student.isPersonel(), "Öğrenci rol yardımcıları tutarlı olmalıdır.");
        assertTrue(student.canAccessScreen(ScreenType.OGRENCI_PROFIL), "Öğrenci kendi profiline erişebilmelidir.");
        assertTrue(student.canAccessScreen(ScreenType.OGRENCI_ODA_ARKADASLARIM), "Öğrenci oda ekranına erişebilmelidir.");
        assertTrue(!student.canAccessScreen(ScreenType.PERSONEL_OGRENCI_YONETIMI), "Öğrenci personel öğrenci yönetimine erişememelidir.");
        assertTrue(!student.canAccessScreen(ScreenType.PERSONEL_ODA_YONETIMI), "Öğrenci personel oda yönetimine erişememelidir.");
        assertTrue(!student.canAccessScreen(ScreenType.PERSONEL_IZIN_ONAY), "Öğrenci izin onay ekranına erişememelidir.");

        UserCreationData staffData = UserCreationData.builder()
                .id(1)
                .kullaniciAdi("personel1")
                .ad("Ahmet")
                .soyad("Yılmaz")
                .email("personel@yurt.edu.tr")
                .telefon("05551112233")
                .sifre(SEED_HASH_123456)
                .aktif(true)
                .personelId(1)
                .personelNo("PRS-1001")
                .unvan("Yurt Müdürü")
                .build();

        AbstractUser staff = UserFactory.createUser(Role.YURT_PERSONELI, staffData);
        assertTrue(staff instanceof YurtPersoneli, "YURT_PERSONELI rolü YurtPersoneli nesnesi üretmelidir.");
        assertTrue(staff.getRole() == Role.YURT_PERSONELI, "Personel rolü YURT_PERSONELI olmalıdır.");
        assertTrue(staff.isPersonel() && !staff.isOgrenci(), "Personel rol yardımcıları tutarlı olmalıdır.");
        assertTrue(staff.canAccessScreen(ScreenType.PERSONEL_OGRENCI_YONETIMI), "Personel öğrenci yönetimine erişebilmelidir.");
        assertTrue(staff.canAccessScreen(ScreenType.PERSONEL_YERLESTIRME), "Personel yerleştirme ekranına erişebilmelidir.");
        assertTrue(staff.canAccessScreen(ScreenType.PERSONEL_IZIN_RAPOR), "Personel izin raporuna erişebilmelidir.");

        boolean invalidRejected = false;
        try {
            UserFactory.createUser("GECERSIZ_ROL", studentData);
        } catch (IllegalArgumentException expected) {
            invalidRejected = true;
        }
        assertTrue(invalidRejected, "Geçersiz rol için IllegalArgumentException fırlatılmalıdır.");
        System.out.println("[PASS] UserFactory & AbstractUser authorization checks");
    }

    private static void testSessionManagerLifecycle() {
        SessionManager session = SessionManager.getInstance();
        session.logout();
        assertTrue(!session.isLoggedIn(), "Başlangıçta oturum kapalı olmalıdır.");

        AbstractUser student = UserFactory.createUser(Role.OGRENCI, UserCreationData.builder()
                .id(2)
                .kullaniciAdi("ogr1")
                .ad("Zeynep")
                .soyad("Kaya")
                .email("ogr1@yurt.edu.tr")
                .ogrenciNo("20240001")
                .build());

        session.login(student);
        assertTrue(session.isLoggedIn(), "Login sonrası oturum açık olmalıdır.");
        assertTrue(session.getCurrentUser() == student, "Aktif kullanıcı login olan nesne olmalıdır.");
        assertTrue(session.hasRole(Role.OGRENCI), "Aktif rol OGRENCI olmalıdır.");
        assertTrue(session.canAccess(ScreenType.OGRENCI_PROFIL), "SessionManager öğrenci ekranına izin vermelidir.");
        assertTrue(!session.canAccess(ScreenType.PERSONEL_IZIN_ONAY), "SessionManager personel ekranını engellemelidir.");

        session.logout();
        assertTrue(!session.isLoggedIn(), "Logout sonrası oturum kapanmalıdır.");
        assertTrue(session.getCurrentUser() == null, "Logout sonrası aktif kullanıcı null olmalıdır.");
        System.out.println("[PASS] SessionManager lifecycle checks");
    }

    private static void testPasswordUtil() {
        String computed = PasswordUtil.sha256("123456");
        assertTrue(SEED_HASH_123456.equals(computed),
                "PasswordUtil.sha256('123456') seed.sql hash'i ile eşleşmelidir.");
        assertTrue(PasswordUtil.verify("123456", SEED_HASH_123456), "Doğru şifre verify=true dönmelidir.");
        assertTrue(!PasswordUtil.verify("yanlis", SEED_HASH_123456), "Yanlış şifre verify=false dönmelidir.");
        System.out.println("[PASS] PasswordUtil SHA-256 checks");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
    }
}
