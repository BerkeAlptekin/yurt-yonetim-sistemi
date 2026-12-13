# Faz 1 — Ekip İçi Ortak Mimari Sözleşme (PRJ-2: Yurt Yönetim Sistemi)

Bu belge, 3 kişilik ekibin **Faz 2**'de paralel ve çakışmasız geliştirme yapabilmesi için kesinleştirilen teknoloji, paket, veritabanı, tasarım deseni ve modüller arası arayüz sözleşmelerini tanımlar.

---

## 1. Teknoloji Yığını
* **Dil:** Java 17 (LTS)
* **Derleme / Bağımlılık Yönetimi:** Maven (`pom.xml`)
* **Kullanıcı Arayüzü (GUI):** JavaFX 17.0.12 (saf Java masaüstü arayüzü)
* **Veritabanı:** SQLite (`sqlite-jdbc` 3.46.1.0), çalışma zamanı dosyası: `data/yurt_yonetim.db`

---

## 2. GitHub Dal (Branch) ve Sorumluluk Planı
| Üye | GitHub Dalı | Sorumluluk Alanı | Tasarım Desenleri & Soyutlama |
| :--- | :--- | :--- | :--- |
| **1. Kişi** | `feat/auth-users` | DB çekirdeği, kimlik doğrulama, rol bazlı yetki, öğrenci CRUD & profil, ER & Use-Case | `Singleton` (`DatabaseConnection`, `SessionManager`), `Factory` (`UserFactory`), `AbstractUser` (`Ogrenci`, `YurtPersoneli`) |
| **2. Kişi** | `feat/rooms-placement` | Bina/oda CRUD, öğrenci yerleştirme, oda değişikliği, doluluk takibi, Class Diagram | `Strategy` (`SearchStrategy`), `Facade` (`PlacementFacade`), `AbstractRoom` (`StandartOda`, `OzelOda`) |
| **3. Kişi** | `feat/leaves-observer` | İzin talebi CRUD, onay/red, bildirimler, tarih aralığı raporu, Sequence Diagram, `README.md` | `State` (`LeaveRequestState`), `Observer` (`LeaveObserver` / `NotificationManager`) |

---

## 3. Paket (Package) Mimarisi
```text
com.yurt
├── config              # Singleton sınıfları: DatabaseConnection, SessionManager
├── model               # AbstractUser, Ogrenci, YurtPersoneli, Role, ScreenType, (Faz 2: AbstractRoom, LeaveRequest vb.)
├── pattern
│   ├── factory         # UserFactory, UserCreationData (1. Kişi)
│   ├── strategy        # SearchStrategy somut sınıfları (2. Kişi)
│   ├── facade          # PlacementFacade (2. Kişi)
│   ├── state           # LeaveRequestState, PendingState, ApprovedState, RejectedState (3. Kişi)
│   └── observer        # LeaveObserver, NotificationManager (3. Kişi)
├── contract            # Modüller arası ortak arayüz ve DTO sözleşmeleri
├── dao                 # Veritabanı erişim sınıfları (UserDAO, StudentDAO, RoomDAO, PlacementDAO, LeaveRequestDAO...)
├── service             # İş kuralları ve servis sınıfları
├── ui                  # JavaFX ekranları ve denetleyicileri
└── util                # PasswordUtil ve ortak yardımcılar
```

---

## 4. Veritabanı Tabloları (`src/main/resources/db/schema.sql`)
1. `users` — Ortak kullanıcı kimlik bilgileri (`username`, `email`, `password_hash`, `role`, vb.)
2. `students` — Öğrenci detayları (`user_id` FK, `student_no`, `address`, `department`, `emergency_contact`, `enrollment_date`)
3. `staff` — Yurt personeli detayları (`user_id` FK, `staff_no`, `title`)
4. `buildings` — Yurt/bina bilgileri (`name`, `code`, `address`, `floor_count`)
5. `rooms` — Odalar (`building_id` FK, `room_no`, `room_type` [`STANDART`/`OZEL`], `floor`, `capacity`, `features`)
6. `placements` — Öğrenci-oda yerleştirmeleri (`student_id` FK, `room_id` FK, `assigned_by_staff_id` FK, `start_date`, `end_date`, `is_active`). **Kısmi benzersiz indeks (`idx_placements_one_active_per_student`)** aynı öğrencinin aynı anda 2 aktif odada bulunmasını DB seviyesinde engeller.
7. `leave_requests` — İzin talepleri (`student_id` FK, `start_date`, `end_date`, `reason`, `status` [`BEKLEMEDE`/`ONAYLANDI`/`REDDEDILDI`], `staff_note`, `decided_by_staff_id` FK). `CHECK (end_date >= start_date)` kuralı DB seviyesinde uygulanır.
8. `notifications` — Bildirim kayıtları (`user_id` FK, `leave_request_id` FK, `title`, `message`, `is_read`, `created_at`).

---

## 5. Modüller Arası Temas Noktaları (Kesinleştirilen İmzalar)
1. **Aktif Oturum (1. Kişi sağlar → 2. ve 3. Kişi kullanır):**
   * `SessionManager.getInstance().getCurrentUser()` → `AbstractUser`
   * `SessionManager.getInstance().hasRole(Role.YURT_PERSONELI)` → `boolean`
   * `SessionManager.getInstance().canAccess(ScreenType)` → `boolean`
2. **Arama Stratejisi (2. Kişi implemente eder → 1. ve 2. Kişi kullanır):**
   * `com.yurt.contract.SearchStrategy<T>`: `List<T> search(List<T> items, String keyword)`
3. **Öğrenci İzin Geçmişi (3. Kişi implemente eder → 1. Kişi Öğrenci Detay ekranında kullanır):**
   * `com.yurt.contract.LeaveHistoryProvider`: `List<LeaveHistoryRecord> getLeaveHistoryByStudentId(int studentId)`

---

## 6. Demo Giriş Bilgileri (`seed.sql`)
Tüm demo kullanıcıların şifresi **`123456`** (SHA-256 özeti `seed.sql` içinde kayıtlıdır):

| Rol | Kullanıcı Adı | E-posta | Öğrenci / Personel No | Şifre |
| :--- | :--- | :--- | :--- | :--- |
| Yurt Personeli | `personel1` | `personel@yurt.edu.tr` | `PRS-1001` | `123456` |
| Öğrenci 1 (Oda 101) | `ogr1` | `ogr1@yurt.edu.tr` | `20240001` | `123456` |
| Öğrenci 2 (Oda 101) | `ogr2` | `ogr2@yurt.edu.tr` | `20240002` | `123456` |
| Öğrenci 3 (Odasız) | `ogr3` | `ogr3@yurt.edu.tr` | `20240003` | `123456` |
