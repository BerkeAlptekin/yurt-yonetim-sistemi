# Sequence Diyagramı — PRJ-2: Yurt Yönetim Sistemi

Bu belge, sistemdeki iki kritik iş akışındaki nesne etkileşimlerini gerçek kaynak kod metot imzalarıyla gösterir.

---

## 1. İzin Talebi Oluşturma → Personel Onay/Red → State & Observer Bildirim Akışı

```mermaid
sequenceDiagram
    actor Ogrenci as "Öğrenci (UI)"
    actor Personel as "Yurt Personeli (UI)"
    participant LS as "LeaveService"
    participant LD as "LeaveDAO"
    participant LR as "LeaveRequest"
    participant PS as "PendingState"
    participant AS as "ApprovedState"
    participant NM as "NotificationManager"
    participant DBO as "DatabaseNotificationObserver"
    participant DB as "DatabaseConnection (SQLite)"

    Note over Ogrenci,DB: 1. Öğrenci İzin Talebi Oluşturur
    Ogrenci->>LS: submitLeaveRequest(startDate, endDate, reason)
    LS->>LS: requireStudent() ve tarih doğrulama (endDate >= startDate)
    LS->>LR: new LeaveRequest(0, studentId, startDate, endDate, reason)
    LR->>PS: state = new PendingState()
    LS->>LD: addLeaveRequest(request)
    LD->>DB: INSERT INTO leave_requests (...)
    DB-->>LD: generated id
    LD-->>Ogrenci: true (Talep BEKLEMEDE)

    Note over Personel,DB: 2. Yurt Personeli Onaylar (State + Observer)
    Personel->>LS: approveLeaveRequest(requestId, staffNote)
    LS->>LS: requireStaff() & requireScreenAccess(PERSONEL_IZIN_ONAY)
    LS->>LD: getAllLeaveRequests()
    LD-->>LS: LeaveRequest (PendingState)
    LS->>LR: approve(staffNote)
    LR->>LR: validateDates()
    LR->>PS: approve(request, staffNote)
    PS->>AS: request.setState(new ApprovedState())
    PS-->>LR: state = ONAYLANDI, staffNote güncellendi
    LS->>LD: updateLeaveStatus(requestId, "ONAYLANDI", staffNote, personelId)
    LD->>DB: UPDATE leave_requests SET status = 'ONAYLANDI' ...
    DB-->>LD: true
    LS->>NM: notifyObservers(request)
    NM->>DBO: update(request)
    DBO->>DB: INSERT INTO notifications (user_id, leave_request_id, title, message)
    NM-->>Personel: Observer bildirimleri tamamlandı
```

---

## 2. Öğrenci Yerleştirme ve Atomik Oda Değişikliği Akışı (`PlacementFacade`)

```mermaid
sequenceDiagram
    actor Personel as "Yurt Personeli (StaffPlacementView)"
    participant PF as "PlacementFacade"
    participant SD as "StudentDAO"
    participant RD as "RoomDAO"
    participant PD as "PlacementDAO"
    participant AR as "AbstractRoom (StandartOda / OzelOda)"
    participant DB as "DatabaseConnection (SQLite)"

    Note over Personel,DB: Öğrenci Odaya Yerleştirme (Negatif Kontroller Dahil)
    Personel->>PF: placeStudent(studentId, roomId, startDate, notes)
    PF->>PF: authService.requireStaff()
    PF->>SD: findByStudentIdWithRoom(studentId)
    PF->>RD: findById(roomId)
    RD-->>PF: AbstractRoom
    PF->>PD: findActivePlacementByStudentId(studentId)
    alt Öğrenci başka odada aktif
        PF-->>Personel: ValidationException (Çift aktif oda engellendi)
    else Aktif oda yok
        PF->>PD: countActiveOccupantsByRoomId(roomId)
        PD-->>PF: currentOccupants
        PF->>AR: hasAvailableCapacity(currentOccupants)
        alt Oda kapasitesi dolu
            PF-->>Personel: ValidationException (Dolu oda engellendi)
        else Müsait yatak var
            PF->>PD: createPlacement(studentId, roomId, staffId, startDate, notes)
            PD->>DB: INSERT INTO placements (..., is_active = 1)
            DB-->>PF: PlacementRecord
        end
    end

    Note over Personel,DB: Atomik Oda Değişikliği (Transaction)
    Personel->>PF: changeRoom(studentId, newRoomId, changeDate, notes)
    PF->>PD: findActivePlacementByStudentId(studentId)
    PF->>RD: findById(newRoomId)
    PF->>AR: hasAvailableCapacity(newOccupants)
    PF->>PD: changeRoomTransaction(oldId, studentId, newRoomId, staffId, date, notes)
    PD->>DB: BEGIN TRANSACTION -> UPDATE eski is_active=0 -> INSERT yeni is_active=1 -> COMMIT
    DB-->>Personel: Yeni PlacementRecord
```
