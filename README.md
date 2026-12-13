# PRJ-2: Yurt Yönetim Sistemi

**Ders:** Kırklareli Üniversitesi — Yazılım Mimarisi ve Tasarımı (Dönem Projesi)

Yurt öğrencilerinin profil, oda ve izin işlemlerini; yurt personelinin ise öğrenci, oda, yerleştirme ve izin taleplerini yönetebildiği **Java 17 + JavaFX + SQLite** tabanlı masaüstü uygulamasıdır.

---

## Kullanılan Teknolojiler
* **Programlama Dili:** Java 17
* **Arayüz (GUI):** JavaFX 17.0.12
* **Veritabanı:** SQLite (`sqlite-jdbc` 3.46.1.0)
* **Proje / Bağımlılık Yönetimi:** Apache Maven

---

## Ekip Görev Dağılımı
| Üye | Modül | Tasarım Desenleri / Soyutlama | GitHub Dalı |
| :--- | :--- | :--- | :--- |
| **1. Kişi** | Çekirdek, Veritabanı, Kimlik Doğrulama & Kullanıcılar | `Singleton`, `Factory`, `AbstractUser` (`Ogrenci`, `YurtPersoneli`) | `feat/auth-users` |
| **2. Kişi** | Oda Yönetimi, Yerleştirme & Arama | `Strategy`, `Facade`, `AbstractRoom` (`StandartOda`, `OzelOda`) | `feat/rooms-placement` |
| **3. Kişi** | İzin Süreçleri, Bildirimler & Raporlama | `State`, `Observer` | `feat/leaves-observer` |

---

## Kurulum ve Çalıştırma (IntelliJ IDEA)
1. Projeyi IntelliJ IDEA ile `pom.xml` dosyasını seçerek **Maven Project** olarak açın.
2. Proje SDK olarak **JDK 17** seçili olduğundan emin olun.
3. Maven bağımlılıklarının (JavaFX ve `sqlite-jdbc`) indirilmesini bekleyin.
4. Veritabanı şeması (`src/main/resources/db/schema.sql`) ve demo verileri (`src/main/resources/db/seed.sql`), `DatabaseConnection.getInstance().initializeDatabase(true)` çağrısı ile ilk çalıştırmada otomatik oluşturulur.

> Detaylı ekip içi mimari sözleşme ve demo kullanıcı bilgileri için [docs/ARCHITECTURE_CONTRACT.md](docs/ARCHITECTURE_CONTRACT.md) dosyasına bakın.

*(Not: Bu `README.md` Faz 1 başlangıç taslağıdır; Faz 4'te tüm UML diyagramları, tasarım deseni açıklamaları ve ekip GitHub profil bağlantılarıyla tamamlanacaktır.)*
