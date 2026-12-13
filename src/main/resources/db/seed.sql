-- PRJ-2: Yurt Yönetim Sistemi — Demo Başlangıç Verileri
-- Tüm demo hesapların şifresi: 123456
-- SHA-256('123456') = 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92

PRAGMA foreign_keys = ON;

-- Kullanıcılar (1 Personel + 3 Öğrenci)
INSERT INTO users (id, username, email, password_hash, first_name, last_name, phone, role, is_active) VALUES
    (1, 'personel1', 'personel@yurt.edu.tr', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Ahmet',  'Yılmaz', '05551112233', 'YURT_PERSONELI', 1),
    (2, 'ogr1',      'ogr1@yurt.edu.tr',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Zeynep', 'Kaya',   '05552223344', 'OGRENCI',        1),
    (3, 'ogr2',      'ogr2@yurt.edu.tr',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Mehmet', 'Demir',  '05553334455', 'OGRENCI',        1),
    (4, 'ogr3',      'ogr3@yurt.edu.tr',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Elif',   'Şahin',  '05554445566', 'OGRENCI',        1);

-- Yurt Personeli
INSERT INTO staff (id, user_id, staff_no, title) VALUES
    (1, 1, 'PRS-1001', 'Yurt Müdürü');

-- Öğrenciler
INSERT INTO students (id, user_id, student_no, address, department, emergency_contact, enrollment_date) VALUES
    (1, 2, '20240001', 'İstanbul / Kadıköy', 'Yazılım Mühendisliği',    '05559001122', '2026-09-15'),
    (2, 3, '20240002', 'Bursa / Nilüfer',    'Bilgisayar Mühendisliği', '05559002233', '2026-09-15'),
    (3, 4, '20240003', 'Tekirdağ / Çorlu',   'Yazılım Mühendisliği',    '05559003344', '2026-09-16');

-- Binalar
INSERT INTO buildings (id, name, code, address, floor_count) VALUES
    (1, 'A Blok - Merkez Yurt', 'A-BLOK', 'Kırklareli Üniversitesi Kayalı Kampüsü', 4),
    (2, 'B Blok - Yeni Yurt',   'B-BLOK', 'Kırklareli Üniversitesi Kayalı Kampüsü', 5);

-- Odalar (101 kapasite 2 -> dolu oda senaryosu için hazır; 102 ve 201 müsait)
INSERT INTO rooms (id, building_id, room_no, room_type, floor, capacity, features, is_active) VALUES
    (1, 1, '101', 'STANDART', 1, 2, 'Çalışma Masası, Dolap, Wi-Fi',             1),
    (2, 1, '102', 'OZEL',     1, 1, 'Özel Banyo, Klima, Mini Buzdolabı, Wi-Fi', 1),
    (3, 2, '201', 'STANDART', 2, 3, 'Balkon, Çalışma Masası, Dolap, Wi-Fi',     1);

-- Yerleştirmeler (ogr1 ve ogr2 -> Oda 101 dolu; ogr3 -> henüz yerleştirilmemiş)
INSERT INTO placements (id, student_id, room_id, assigned_by_staff_id, start_date, end_date, is_active, notes) VALUES
    (1, 1, 1, 1, '2026-09-16', NULL, 1, 'Dönem başı yerleştirme'),
    (2, 2, 1, 1, '2026-09-16', NULL, 1, 'Dönem başı yerleştirme');

-- İzin Talepleri (1 ONAYLANDI, 1 BEKLEMEDE)
INSERT INTO leave_requests (id, student_id, start_date, end_date, reason, status, staff_note, decided_by_staff_id, decided_at) VALUES
    (1, 1, '2026-10-10', '2026-10-12', 'Aile ziyareti',      'ONAYLANDI', 'İyi yolculuklar.', 1, '2026-10-08 14:30:00'),
    (2, 2, '2026-12-18', '2026-12-20', 'Hafta sonu ev izni', 'BEKLEMEDE', NULL,               NULL, NULL);

-- Bildirimler
INSERT INTO notifications (id, user_id, leave_request_id, title, message, is_read) VALUES
    (1, 2, 1, 'İzin Talebiniz Onaylandı', '10.10.2026 - 12.10.2026 tarihli izin talebiniz onaylanmıştır. Personel notu: İyi yolculuklar.', 0);
