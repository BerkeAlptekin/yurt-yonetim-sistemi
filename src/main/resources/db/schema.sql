-- PRJ-2: Yurt Yönetim Sistemi — İlişkisel Veritabanı Şeması (SQLite)
-- Sorumlu: 1. Kişi (Tüm 3 modülün 8 tablosunu ve ilişkilerini içerir)

PRAGMA foreign_keys = ON;

-- 1. Ortak Kullanıcılar Tablosu (AbstractUser)
CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT    NOT NULL UNIQUE,
    email         TEXT    NOT NULL UNIQUE,
    password_hash TEXT    NOT NULL,
    first_name    TEXT    NOT NULL,
    last_name     TEXT    NOT NULL,
    phone         TEXT,
    role          TEXT    NOT NULL CHECK (role IN ('OGRENCI', 'YURT_PERSONELI')),
    is_active     INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
    created_at    TEXT    NOT NULL DEFAULT (datetime('now'))
);

-- 2. Öğrenciler Tablosu (Ogrenci — users ile 1-1 ilişkili)
CREATE TABLE IF NOT EXISTS students (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id           INTEGER NOT NULL UNIQUE,
    student_no        TEXT    NOT NULL UNIQUE,
    address           TEXT,
    department        TEXT,
    emergency_contact TEXT,
    enrollment_date   TEXT    NOT NULL DEFAULT (date('now')),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Yurt Personeli Tablosu (YurtPersoneli — users ile 1-1 ilişkili)
CREATE TABLE IF NOT EXISTS staff (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id  INTEGER NOT NULL UNIQUE,
    staff_no TEXT    NOT NULL UNIQUE,
    title    TEXT    NOT NULL DEFAULT 'Yurt Personeli',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. Binalar / Yurt Blokları Tablosu (2. Kişi)
CREATE TABLE IF NOT EXISTS buildings (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL UNIQUE,
    code        TEXT    NOT NULL UNIQUE,
    address     TEXT,
    floor_count INTEGER NOT NULL DEFAULT 1 CHECK (floor_count > 0)
);

-- 5. Odalar Tablosu (2. Kişi — AbstractRoom: StandartOda / OzelOda)
CREATE TABLE IF NOT EXISTS rooms (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    building_id INTEGER NOT NULL,
    room_no     TEXT    NOT NULL,
    room_type   TEXT    NOT NULL CHECK (room_type IN ('STANDART', 'OZEL')),
    floor       INTEGER NOT NULL DEFAULT 1,
    capacity    INTEGER NOT NULL CHECK (capacity > 0),
    features    TEXT,
    is_active   INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
    UNIQUE (building_id, room_no),
    FOREIGN KEY (building_id) REFERENCES buildings(id) ON DELETE RESTRICT
);

-- 6. Öğrenci Yerleştirme Tablosu (2. Kişi — PlacementFacade)
CREATE TABLE IF NOT EXISTS placements (
    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id           INTEGER NOT NULL,
    room_id              INTEGER NOT NULL,
    assigned_by_staff_id INTEGER,
    start_date           TEXT    NOT NULL,
    end_date             TEXT,
    is_active            INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
    notes                TEXT,
    created_at           TEXT    NOT NULL DEFAULT (datetime('now')),
    CHECK (end_date IS NULL OR end_date >= start_date),
    FOREIGN KEY (student_id)           REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id)              REFERENCES rooms(id)    ON DELETE RESTRICT,
    FOREIGN KEY (assigned_by_staff_id) REFERENCES staff(id)    ON DELETE SET NULL
);

-- 7. İzin Talepleri Tablosu (3. Kişi — LeaveRequestState)
CREATE TABLE IF NOT EXISTS leave_requests (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id          INTEGER NOT NULL,
    start_date          TEXT    NOT NULL,
    end_date            TEXT    NOT NULL,
    reason              TEXT    NOT NULL,
    status              TEXT    NOT NULL DEFAULT 'BEKLEMEDE'
                        CHECK (status IN ('BEKLEMEDE', 'ONAYLANDI', 'REDDEDILDI')),
    staff_note          TEXT,
    decided_by_staff_id INTEGER,
    created_at          TEXT    NOT NULL DEFAULT (datetime('now')),
    decided_at          TEXT,
    CHECK (end_date >= start_date),
    FOREIGN KEY (student_id)          REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (decided_by_staff_id) REFERENCES staff(id)    ON DELETE SET NULL
);

-- 8. Bildirimler Tablosu (3. Kişi — Observer / NotificationManager)
CREATE TABLE IF NOT EXISTS notifications (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id          INTEGER NOT NULL,
    leave_request_id INTEGER,
    title            TEXT    NOT NULL,
    message          TEXT    NOT NULL,
    is_read          INTEGER NOT NULL DEFAULT 0 CHECK (is_read IN (0, 1)),
    created_at       TEXT    NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (user_id)          REFERENCES users(id)          ON DELETE CASCADE,
    FOREIGN KEY (leave_request_id) REFERENCES leave_requests(id) ON DELETE CASCADE
);

-- Kritik İş Kuralı İndeksi: Bir öğrenci aynı anda yalnızca 1 aktif odada bulunabilir
CREATE UNIQUE INDEX IF NOT EXISTS idx_placements_one_active_per_student
    ON placements(student_id) WHERE is_active = 1;

-- Performans İndeksleri
CREATE INDEX IF NOT EXISTS idx_rooms_building_id         ON rooms(building_id);
CREATE INDEX IF NOT EXISTS idx_placements_room_active    ON placements(room_id, is_active);
CREATE INDEX IF NOT EXISTS idx_leave_requests_student_id ON leave_requests(student_id);
CREATE INDEX IF NOT EXISTS idx_leave_requests_status     ON leave_requests(status);
CREATE INDEX IF NOT EXISTS idx_leave_requests_dates      ON leave_requests(start_date, end_date);
CREATE INDEX IF NOT EXISTS idx_notifications_user_read   ON notifications(user_id, is_read);
