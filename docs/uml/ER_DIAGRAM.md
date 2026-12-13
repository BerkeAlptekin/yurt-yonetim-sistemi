# ER Diyagramı — PRJ-2: Yurt Yönetim Sistemi

Bu belge, [`src/main/resources/db/schema.sql`](../../src/main/resources/db/schema.sql) içindeki 8 ilişkisel SQLite tablosunu, tüm sütunları, birincil/yabancı/tekil anahtarları ve iş kuralı kısıtlarını kaynak kodla birebir eşleşecek şekilde belgeler.

## 1. İlişkisel Veritabanı Diyagramı

```mermaid
erDiagram
    users ||--o| students : "1-1 (user_id)"
    users ||--o| staff : "1-1 (user_id)"
    users ||--o{ notifications : "alir (user_id)"

    buildings ||--o{ rooms : "icerir (building_id)"
    rooms ||--o{ placements : "barindirir (room_id)"
    students ||--o{ placements : "yerlesir (student_id)"
    staff ||--o{ placements : "atama yapar (assigned_by_staff_id)"

    students ||--o{ leave_requests : "talep olusturur (student_id)"
    staff ||--o{ leave_requests : "karar verir (decided_by_staff_id)"
    leave_requests ||--o{ notifications : "tetikler (leave_request_id)"

    users {
        INTEGER id PK
        TEXT username UK "NOT NULL"
        TEXT email UK "NOT NULL"
        TEXT password_hash "NOT NULL"
        TEXT first_name "NOT NULL"
        TEXT last_name "NOT NULL"
        TEXT phone
        TEXT role "CHECK OGRENCI | YURT_PERSONELI"
        INTEGER is_active "DEFAULT 1, CHECK 0 | 1"
        TEXT created_at "DEFAULT datetime(now)"
    }

    students {
        INTEGER id PK
        INTEGER user_id FK, UK "ON DELETE CASCADE"
        TEXT student_no UK "NOT NULL"
        TEXT address
        TEXT department
        TEXT emergency_contact
        TEXT enrollment_date "DEFAULT date(now)"
    }

    staff {
        INTEGER id PK
        INTEGER user_id FK, UK "ON DELETE CASCADE"
        TEXT staff_no UK "NOT NULL"
        TEXT title "DEFAULT Yurt Personeli"
    }

    buildings {
        INTEGER id PK
        TEXT name UK "NOT NULL"
        TEXT code UK "NOT NULL"
        TEXT address
        INTEGER floor_count "DEFAULT 1, CHECK > 0"
    }

    rooms {
        INTEGER id PK
        INTEGER building_id FK "ON DELETE RESTRICT"
        TEXT room_no "UK(building_id, room_no)"
        TEXT room_type "CHECK STANDART | OZEL"
        INTEGER floor "DEFAULT 1"
        INTEGER capacity "CHECK > 0"
        TEXT features
        INTEGER is_active "DEFAULT 1, CHECK 0 | 1"
    }

    placements {
        INTEGER id PK
        INTEGER student_id FK "ON DELETE CASCADE"
        INTEGER room_id FK "ON DELETE RESTRICT"
        INTEGER assigned_by_staff_id FK "ON DELETE SET NULL"
        TEXT start_date "NOT NULL"
        TEXT end_date "CHECK NULL or >= start_date"
        INTEGER is_active "DEFAULT 1, CHECK 0 | 1"
        TEXT notes
        TEXT created_at "DEFAULT datetime(now)"
    }

    leave_requests {
        INTEGER id PK
        INTEGER student_id FK "ON DELETE CASCADE"
        TEXT start_date "NOT NULL"
        TEXT end_date "CHECK >= start_date"
        TEXT reason "NOT NULL"
        TEXT status "CHECK BEKLEMEDE | ONAYLANDI | REDDEDILDI"
        TEXT staff_note
        INTEGER decided_by_staff_id FK "ON DELETE SET NULL"
        TEXT created_at "DEFAULT datetime(now)"
        TEXT decided_at
    }

    notifications {
        INTEGER id PK
        INTEGER user_id FK "ON DELETE CASCADE"
        INTEGER leave_request_id FK "ON DELETE CASCADE"
        TEXT title "NOT NULL"
        TEXT message "NOT NULL"
        INTEGER is_read "DEFAULT 0, CHECK 0 | 1"
        TEXT created_at "DEFAULT datetime(now)"
    }
```

---

## 2. Tablo Sorumlulukları ve Veritabanı Kısıtları

| Tablo | Modül Sahibi | Kritik Kısıtlar & İndeksler |
| :--- | :--- | :--- |
| `users` | 1. Kişi | `UNIQUE(username)`, `UNIQUE(email)`, `CHECK (role IN ('OGRENCI', 'YURT_PERSONELI'))`, `CHECK (is_active IN (0, 1))` |
| `students` | 1. Kişi | `UNIQUE(user_id)`, `UNIQUE(student_no)`, `FK(user_id) -> users(id) ON DELETE CASCADE` |
| `staff` | 1. Kişi | `UNIQUE(user_id)`, `UNIQUE(staff_no)`, `FK(user_id) -> users(id) ON DELETE CASCADE` |
| `buildings` | 2. Kişi | `UNIQUE(name)`, `UNIQUE(code)`, `CHECK (floor_count > 0)` |
| `rooms` | 2. Kişi | `UNIQUE(building_id, room_no)`, `CHECK (room_type IN ('STANDART', 'OZEL'))`, `CHECK (capacity > 0)`, `idx_rooms_building_id` |
| `placements` | 2. Kişi | Kısmi benzersiz indeks `idx_placements_one_active_per_student ON placements(student_id) WHERE is_active = 1` (aynı anda 2 aktif odayı engeller), `CHECK (end_date IS NULL OR end_date >= start_date)`, `idx_placements_room_active` |
| `leave_requests` | 3. Kişi | `CHECK (status IN ('BEKLEMEDE', 'ONAYLANDI', 'REDDEDILDI'))`, `CHECK (end_date >= start_date)`, `idx_leave_requests_student_id`, `idx_leave_requests_status`, `idx_leave_requests_dates` |
| `notifications` | 3. Kişi | `CHECK (is_read IN (0, 1))`, `FK(user_id) -> users(id) ON DELETE CASCADE`, `FK(leave_request_id) -> leave_requests(id) ON DELETE CASCADE`, `idx_notifications_user_read` |
