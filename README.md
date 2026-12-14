# PRJ-2: Yurt Yönetim Sistemi

**Ders:** Kırklareli Üniversitesi — Mühendislik Fakültesi, Yazılım Mühendisliği Bölümü  
**Ders Adı:** Yazılım Mimarisi ve Tasarımı (Dönem Projesi)

Yurt öğrencilerinin profil, oda/oda arkadaşı ve izin/bildirim işlemlerini; yurt personelinin ise öğrenci, bina/oda, yerleştirme/oda değişikliği, doluluk takibi ve izin onay/raporlama süreçlerini yönetebildiği **Java 17 + JavaFX 17 + SQLite** tabanlı masaüstü uygulamasıdır.

---

## 1. Kullanılan Teknolojiler ve Mimari

* **Programlama Dili:** Java 17 (LTS)
* **Kullanıcı Arayüzü (GUI):** JavaFX 17.0.12 (`com.yurt.MainApp`, `com.yurt.ui.*`)
* **İlişkisel Veritabanı:** SQLite (`sqlite-jdbc` 3.46.1.0 — çalışma zamanı dosyası: `data/yurt_yonetim.db`)
* **Derleme ve Bağımlılık Yönetimi:** Apache Maven (`pom.xml`)

### Paket Mimarisi
```text
com.yurt
├── config              # Singleton sınıfları: DatabaseConnection, SessionManager
├── contract            # Modüller arası sözleşmeler: SearchStrategy<T>, LeaveHistoryProvider, LeaveHistoryRecord
├── dao                 # SQLite JDBC erişim katmanı: UserDAO, StudentDAO, StaffDAO, RoomDAO, PlacementDAO, LeaveDAO
├── model               # AbstractUser (Ogrenci, YurtPersoneli), AbstractRoom (StandartOda, OzelOda), LeaveRequest, DTO'lar
├── pattern
│   ├── factory         # Factory: UserFactory, UserCreationData
│   ├── strategy        # Strategy: RoomSearchContext, SearchByRoomNoStrategy, SearchByBuildingStrategy, SearchStudentBy*
│   ├── facade          # Facade: PlacementFacade
│   ├── state           # State: LeaveRequestState, PendingState, ApprovedState, RejectedState
│   └── observer        # Observer: LeaveObserver, NotificationManager, DatabaseNotificationObserver, Student/StaffLeaveObserver
├── service             # İş kuralları & yetki: AuthService, StudentService, LeaveService, istisna sınıfları
├── ui                  # Rol bazlı JavaFX ekranları: LoginView, MainShellView ve modül ekranları
└── util                # PasswordUtil (SHA-256)
```

---

## 2. Kullanıcı Rolleri ve Yetkilendirme

| Rol | Erişebildiği Ekranlar (`ScreenType`) | Kısıtlar ve Güvenlik Kuralları |
| :--- | :--- | :--- |
| **Öğrenci** (`Role.OGRENCI`) | `OGRENCI_PROFIL`, `OGRENCI_ODA_ARKADASLARIM`, `OGRENCI_IZIN_OLUSTUR`, `OGRENCI_IZIN_GECMISI` | Kullanıcı adı, e-posta veya öğrenci no ile giriş; yalnızca kendi profili, kendi odası, oda arkadaşlarının temel bilgileri ve kendi izin/bildirimlerine erişebilir. |
| **Yurt Personeli** (`Role.YURT_PERSONELI`) | `PERSONEL_OGRENCI_YONETIMI`, `PERSONEL_ODA_YONETIMI`, `PERSONEL_YERLESTIRME`, `PERSONEL_IZIN_ONAY`, `PERSONEL_IZIN_RAPOR` | Öğrenci CRUD ve izin geçmişi detayı, oda CRUD, yerleştirme/oda değişikliği, izin onay/red ve tarih aralığı raporu işlemlerini yönetir. |

---

## 3. Abstract Class ve Tasarım Desenleri (2 Abstract Class + 6 Desen)

| Tür / Desen | Sorumlu | İlgili Sınıflar | Kullanım Amacı ve Çözdüğü Sorun |
| :--- | :--- | :--- | :--- |
| **Abstract Class 1** | 1. Kişi | `AbstractUser`, `Ogrenci`, `YurtPersoneli` | Ortak kullanıcı alanlarını (`id`, `ad`, `soyad`, `email`, `telefon`, `sifre`) ve rol bazlı soyut davranışları (`getRole()`, `getAllowedScreens()`) tek hiyerarşide toplar. |
| **Abstract Class 2** | 2. Kişi | `AbstractRoom`, `StandartOda`, `OzelOda` | Oda ortak alanlarını ve kapasite/doluluk kurallarını (`hasAvailableCapacity()`, `getOccupancyPercent()`) soyutlar; oda tipi farklarını alt sınıflara ayırır. |
| **Singleton** (Zorunlu) | 1. Kişi | `DatabaseConnection`, `SessionManager` | Veritabanı bağlantısı (`PRAGMA foreign_keys = ON`, şema/seed kurulumu) ile aktif kullanıcı oturumunun uygulama genelinde tek örnek üzerinden tutarlı yönetilmesini sağlar. |
| **Factory** (Zorunlu) | 1. Kişi | `UserFactory`, `UserCreationData` | Giriş/kayıt sırasında role göre `Ogrenci` veya `YurtPersoneli` üretimini kapsülleyerek DAO/UI katmanlarını somut kuruculardan ayrıştırır. |
| **Strategy** (Ek-1) | 2. Kişi | `SearchStrategy<T>`, `RoomSearchContext`, `SearchByRoomNoStrategy`, `SearchByBuildingStrategy`, `SearchStudentBy*` | Oda ve öğrenci aramalarındaki farklı filtreleme ölçütlerini `if-else` karmaşası olmadan çalışma zamanında değiştirilebilir hale getirir. |
| **Facade** (Ek-2) | 2. Kişi | `PlacementFacade` | Kapasite kontrolü, çift aktif oda engeli, eski yerleşimi kapatıp yenisini açma (transaction) ve doluluk hesaplama adımlarını tek temiz arayüzde toplar. |
| **State** (Zorunlu) | 3. Kişi | `LeaveRequestState`, `PendingState`, `ApprovedState`, `RejectedState`, `LeaveRequest` | İzin talebinin durum geçişlerini (`BEKLEMEDE` → `ONAYLANDI`/`REDDEDILDI`) nesne durumuna bağlar; onaylı/reddedilmiş taleplerin tekrar değiştirilmesini engeller. |
| **Observer** (Zorunlu) | 3. Kişi | `LeaveObserver`, `NotificationManager`, `DatabaseNotificationObserver`, `StudentLeaveObserver`, `StaffLeaveObserver` | İzin durumu değiştiğinde öğrenciye SQLite `notifications` bildirimi yazılmasını ve ilgili gözlemcilerin otomatik tetiklenmesini sağlar. |

---

## 4. UML Diyagramları ve Mimari Belgeler

* **Mimari Sözleşme:** [`docs/ARCHITECTURE_CONTRACT.md`](docs/ARCHITECTURE_CONTRACT.md)
* **ER Diyagramı (8 Tablo & Kısıtlar):** [`docs/uml/ER_DIAGRAM.md`](docs/uml/ER_DIAGRAM.md)
* **Use-Case Diyagramı & Yetki Matrisi:** [`docs/uml/USE_CASE_DIAGRAM.md`](docs/uml/USE_CASE_DIAGRAM.md)
* **Class Diyagramı:** [`docs/uml/CLASS_DIAGRAM.md`](docs/uml/CLASS_DIAGRAM.md) ve [`docs/class-diagram.pdf`](docs/class-diagram.pdf)
* **Sequence Diyagramı:** [`docs/uml/SEQUENCE_DIAGRAM.md`](docs/uml/SEQUENCE_DIAGRAM.md)

---

## 5. Kurulum ve Çalıştırma

### Ön Koşullar
* **JDK 17** ve **Apache Maven 3.9+**

### Veritabanı Kurulumu
* İlk çalıştırmada `DatabaseConnection.getInstance().initializeDatabase(true)` çağrısı `src/main/resources/db/schema.sql` ile 8 tabloyu ve `src/main/resources/db/seed.sql` ile demo verilerini `data/yurt_yonetim.db` dosyasına otomatik oluşturur.
* İkinci açılışta mevcut `data/yurt_yonetim.db` verileri korunur (`seed.sql` yalnızca `users` boşken çalışır).

### Çalıştırma (Terminal / Maven)
```powershell
mvn javafx:run
```
*(Alternatif olarak IntelliJ IDEA'da `pom.xml` dosyasını Maven Project olarak açıp `com.yurt.Launcher` sınıfını çalıştırabilirsiniz.)*

### Testlerin Çalıştırılması
Projede harici test çerçevesi gerektirmeyen 3 doğrulama paketi yer alır:
* `com.yurt.Phase1SmokeTest` (Singleton, Factory, AbstractUser, PasswordUtil)
* `com.yurt.Phase2IntegrationTest` (Çoklu kimlik girişi, rol/sahiplik izolasyonu, öğrenci CRUD, Türkçe arama, kalıcılık)
* `com.yurt.Phase3FullIntegrationTest` (Dolu oda, çift aktif oda, atomik oda değişikliği, Strategy, State geçişi, Observer DB bildirimi, ters tarih engeli, kapat-aç kalıcılık)

### Demo Giriş Bilgileri (Şifre tüm hesaplar için: `123456`)
| Rol | Kullanıcı Adı | E-posta | Öğrenci / Personel No | Durum |
| :--- | :--- | :--- | :--- | :--- |
| Yurt Personeli | `personel1` | `personel@yurt.edu.tr` | `PRS-1001` | Yurt Müdürü |
| Öğrenci 1 | `ogr1` | `ogr1@yurt.edu.tr` | `20240001` | Oda 101 (A-BLOK) |
| Öğrenci 2 | `ogr2` | `ogr2@yurt.edu.tr` | `20240002` | Oda 101 (A-BLOK) |
| Öğrenci 3 | `ogr3` | `ogr3@yurt.edu.tr` | `20240003` | Odasız (Yerleştirme/Test için) |

---

## 6. Ekip Üyeleri ve GitHub Profil Bağlantıları

| Üye | Sorumluluk Alanı | Dal (Branch) | GitHub Profili |
| :--- | :--- | :--- | :--- |
| **1. Kişi — Berke Alptekin** | DB çekirdeği, kimlik doğrulama, rol yetkisi, öğrenci CRUD/profil, `Singleton`, `Factory`, `AbstractUser`, ER & Use-Case | `feat/auth-users` | [@BerkeAlptekin](https://github.com/BerkeAlptekin) |
| **2. Kişi — Lin Kaym** | Bina/oda CRUD, yerleştirme/oda değişikliği, doluluk, `AbstractRoom`, `Strategy`, `Facade`, Class Diagram | `feat/room-placement` | [@LinKaym9](https://github.com/LinKaym9) |
| **3. Kişi — Milda** | İzin talebi CRUD, onay/red, bildirimler, tarih aralığı raporu, `State`, `Observer`, Sequence & README | `feat/leaves-observer` | [@Millhn](https://github.com/Millhn) |
