package com.yurt.pattern.facade;

import com.yurt.contract.SearchStrategy;
import com.yurt.dao.PlacementDAO;
import com.yurt.dao.RoomDAO;
import com.yurt.dao.StudentDAO;
import com.yurt.model.AbstractRoom;
import com.yurt.model.Building;
import com.yurt.model.Ogrenci;
import com.yurt.model.PlacementRecord;
import com.yurt.model.RoommateInfo;
import com.yurt.model.StudentListItem;
import com.yurt.model.YurtPersoneli;
import com.yurt.pattern.strategy.RoomSearchContext;
import com.yurt.service.AuthService;
import com.yurt.service.ValidationException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Facade Tasarım Deseni (2. Kişi):
 * Oda yönetimi, Strategy tabanlı oda arama, kapasite ve çift aktif oda kontrolleri,
 * öğrenci yerleştirme ve atomik oda değişikliği adımlarını arayüz katmanına tek bir temiz
 * arayüz üzerinden sunar.
 */
public class PlacementFacade {

    private final RoomDAO roomDAO;
    private final PlacementDAO placementDAO;
    private final StudentDAO studentDAO;
    private final AuthService authService;
    private final RoomSearchContext searchContext;

    public PlacementFacade() {
        this(new RoomDAO(), new PlacementDAO(), new StudentDAO(), new AuthService());
    }

    public PlacementFacade(
            RoomDAO roomDAO,
            PlacementDAO placementDAO,
            StudentDAO studentDAO,
            AuthService authService
    ) {
        this.roomDAO = Objects.requireNonNull(roomDAO, "roomDAO null olamaz.");
        this.placementDAO = Objects.requireNonNull(placementDAO, "placementDAO null olamaz.");
        this.studentDAO = Objects.requireNonNull(studentDAO, "studentDAO null olamaz.");
        this.authService = Objects.requireNonNull(authService, "authService null olamaz.");
        this.searchContext = new RoomSearchContext();
    }

    public List<Building> getAllBuildings() {
        authService.requireStaff();
        return roomDAO.findAllBuildings();
    }

    public Building createBuilding(String name, String code, String address, int floorCount) {
        authService.requireStaff();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Bina adı boş bırakılamaz.");
        }
        if (code == null || code.isBlank()) {
            throw new ValidationException("Bina kodu boş bırakılamaz.");
        }
        if (floorCount <= 0) {
            throw new ValidationException("Kat sayısı 0'dan büyük olmalıdır.");
        }
        return roomDAO.createBuilding(name, code, address, floorCount);
    }

    public List<AbstractRoom> getAllRooms() {
        authService.requireStaff();
        return roomDAO.findAllRooms();
    }

    public List<AbstractRoom> searchRooms(SearchStrategy<AbstractRoom> strategy, String keyword) {
        authService.requireStaff();
        List<AbstractRoom> allRooms = roomDAO.findAllRooms();
        if (strategy == null) {
            return allRooms;
        }
        searchContext.setStrategy(strategy);
        return searchContext.executeSearch(allRooms, keyword);
    }

    public AbstractRoom createRoom(
            int buildingId,
            String roomNo,
            String roomTypeCode,
            int floor,
            int capacity,
            String features
    ) {
        authService.requireStaff();
        validateRoomInput(buildingId, roomNo, roomTypeCode, floor, capacity, null);
        return roomDAO.createRoom(buildingId, roomNo, roomTypeCode, floor, capacity, features);
    }

    public AbstractRoom updateRoom(
            int roomId,
            int buildingId,
            String roomNo,
            String roomTypeCode,
            int floor,
            int capacity,
            String features,
            boolean active
    ) {
        authService.requireStaff();
        if (roomDAO.findById(roomId).isEmpty()) {
            throw new ValidationException("Güncellenecek oda bulunamadı.");
        }
        validateRoomInput(buildingId, roomNo, roomTypeCode, floor, capacity, roomId);

        int activeCount = placementDAO.countActiveOccupantsByRoomId(roomId);
        if (capacity < activeCount) {
            throw new ValidationException(
                    "Oda kapasitesi mevcut aktif öğrenci sayısından (" + activeCount + ") küçük olamaz."
            );
        }
        if (!active && activeCount > 0) {
            throw new ValidationException(
                    "İçinde aktif öğrenci (" + activeCount + " kişi) bulunan oda pasif yapılamaz."
            );
        }

        boolean updated = roomDAO.updateRoom(roomId, buildingId, roomNo, roomTypeCode, floor, capacity, features, active);
        if (!updated) {
            throw new ValidationException("Oda güncellenemedi.");
        }
        return roomDAO.findById(roomId)
                .orElseThrow(() -> new ValidationException("Güncellenen oda yeniden okunamadı."));
    }

    public void deleteRoom(int roomId) {
        authService.requireStaff();
        if (roomDAO.findById(roomId).isEmpty()) {
            throw new ValidationException("Silinecek oda bulunamadı.");
        }
        int activeCount = placementDAO.countActiveOccupantsByRoomId(roomId);
        if (activeCount > 0) {
            throw new ValidationException("Aktif öğrencisi bulunan oda silinemez (" + activeCount + " öğrenci).");
        }
        try {
            if (!roomDAO.deleteRoom(roomId)) {
                throw new ValidationException("Oda silinemedi.");
            }
        } catch (SQLException e) {
            throw new ValidationException("Bu odaya bağlı geçmiş yerleştirme kayıtları bulunduğu için oda silinemez.");
        }
    }

    public int getActiveOccupantCount(int roomId) {
        authService.requireAuthenticated();
        return placementDAO.countActiveOccupantsByRoomId(roomId);
    }

    public int getRoomOccupancyPercent(AbstractRoom room) {
        authService.requireAuthenticated();
        if (room == null) {
            return 0;
        }
        int activeCount = placementDAO.countActiveOccupantsByRoomId(room.getId());
        return room.getOccupancyPercent(activeCount);
    }

    public List<PlacementRecord> getAllActivePlacements() {
        authService.requireStaff();
        return placementDAO.findAllActivePlacements();
    }

    /**
     * Öğrenciyi hedef odaya yerleştirir (kapasite kontrolü + çift aktif oda kontrolü).
     */
    public PlacementRecord placeStudent(int studentId, int roomId, String startDate, String notes) {
        YurtPersoneli staff = authService.requireStaff();

        StudentListItem student = studentDAO.findByStudentIdWithRoom(studentId)
                .orElseThrow(() -> new ValidationException("Öğrenci bulunamadı (ID: " + studentId + ")."));
        if (!student.isAktif()) {
            throw new ValidationException("Pasif durumdaki öğrenci odaya yerleştirilemez.");
        }

        AbstractRoom targetRoom = roomDAO.findById(roomId)
                .orElseThrow(() -> new ValidationException("Hedef oda bulunamadı (ID: " + roomId + ")."));
        if (!targetRoom.isAktif()) {
            throw new ValidationException("Pasif durumdaki odaya yerleştirme yapılamaz.");
        }

        Optional<PlacementRecord> existingActive = placementDAO.findActivePlacementByStudentId(studentId);
        if (existingActive.isPresent()) {
            AbstractRoom currentRoom = existingActive.get().getRoom();
            throw new ValidationException(
                    "Öğrenci zaten " + currentRoom.getBinaKodu() + " / Oda " + currentRoom.getOdaNo()
                            + " kaydında aktif olarak yerleşik! Oda değişikliği işlemini kullanınız."
            );
        }

        int currentOccupants = placementDAO.countActiveOccupantsByRoomId(roomId);
        if (!targetRoom.hasAvailableCapacity(currentOccupants)) {
            throw new ValidationException(
                    "Oda " + targetRoom.getOdaNo() + " kapasitesi dolu (" + currentOccupants + "/"
                            + targetRoom.getKapasite() + ")! Yeni öğrenci yerleştirilemez."
            );
        }

        String effectiveStart = normalizeDate(startDate);
        return placementDAO.createPlacement(studentId, roomId, staff.getPersonelId(), effectiveStart, notes);
    }

    /**
     * Öğrencinin mevcut odasını atomik transaction ile başka bir odaya taşır.
     */
    public PlacementRecord changeRoom(int studentId, int newRoomId, String changeDate, String notes) {
        YurtPersoneli staff = authService.requireStaff();

        PlacementRecord active = placementDAO.findActivePlacementByStudentId(studentId)
                .orElseThrow(() -> new ValidationException("Öğrencinin aktif bir oda yerleştirmesi bulunamadı."));

        if (active.getRoom().getId() == newRoomId) {
            throw new ValidationException("Öğrenci zaten seçilen odada kalmaktadır.");
        }

        AbstractRoom newRoom = roomDAO.findById(newRoomId)
                .orElseThrow(() -> new ValidationException("Yeni oda bulunamadı (ID: " + newRoomId + ")."));
        if (!newRoom.isAktif()) {
            throw new ValidationException("Pasif durumdaki odaya geçiş yapılamaz.");
        }

        int newOccupants = placementDAO.countActiveOccupantsByRoomId(newRoomId);
        if (!newRoom.hasAvailableCapacity(newOccupants)) {
            throw new ValidationException(
                    "Yeni oda (" + newRoom.getOdaNo() + ") kapasitesi dolu (" + newOccupants + "/"
                            + newRoom.getKapasite() + "), oda değişikliği yapılamadı!"
            );
        }

        String effectiveDate = normalizeDate(changeDate);
        if (active.getStartDate() != null && effectiveDate.compareTo(active.getStartDate()) < 0) {
            effectiveDate = active.getStartDate();
        }
        return placementDAO.changeRoomTransaction(
                active.getId(),
                studentId,
                newRoomId,
                staff.getPersonelId(),
                effectiveDate,
                notes
        );
    }

    public void removeStudentFromRoom(int studentId, String endDate) {
        authService.requireStaff();
        PlacementRecord active = placementDAO.findActivePlacementByStudentId(studentId)
                .orElseThrow(() -> new ValidationException("Öğrencinin aktif oda yerleştirmesi bulunamadı."));
        String effectiveEnd = normalizeDate(endDate);
        if (active.getStartDate() != null && effectiveEnd.compareTo(active.getStartDate()) < 0) {
            effectiveEnd = active.getStartDate();
        }
        if (!placementDAO.endPlacement(active.getId(), effectiveEnd)) {
            throw new ValidationException("Yerleştirme kaydı sonlandırılamadı.");
        }
    }

    /**
     * Öğrenci yalnızca kendi aktif odasını görebilir.
     */
    public Optional<PlacementRecord> getOwnActivePlacement() {
        Ogrenci current = authService.requireStudent();
        return placementDAO.findActivePlacementByStudentId(current.getOgrenciId());
    }

    /**
     * Öğrenci yalnızca kendi odasındaki öğrencilerin izin verilen temel bilgilerini görebilir.
     */
    public List<RoommateInfo> getOwnRoommates() {
        Optional<PlacementRecord> own = getOwnActivePlacement();
        if (own.isEmpty()) {
            return List.of();
        }
        return placementDAO.findRoommatesByRoomId(own.get().getRoom().getId());
    }

    private void validateRoomInput(
            int buildingId,
            String roomNo,
            String roomTypeCode,
            int floor,
            int capacity,
            Integer excludeRoomId
    ) {
        if (roomDAO.findBuildingById(buildingId).isEmpty()) {
            throw new ValidationException("Seçilen yurt binası bulunamadı.");
        }
        if (roomNo == null || roomNo.isBlank()) {
            throw new ValidationException("Oda numarası boş bırakılamaz.");
        }
        if (roomTypeCode == null || (!"STANDART".equalsIgnoreCase(roomTypeCode.trim())
                && !"OZEL".equalsIgnoreCase(roomTypeCode.trim()))) {
            throw new ValidationException("Geçersiz oda tipi. STANDART veya OZEL olmalıdır.");
        }
        if (floor <= 0) {
            throw new ValidationException("Kat numarası 0'dan büyük olmalıdır.");
        }
        if (capacity <= 0) {
            throw new ValidationException("Oda kapasitesi 0'dan büyük olmalıdır.");
        }
        if (roomDAO.existsByBuildingAndRoomNo(buildingId, roomNo, excludeRoomId)) {
            throw new ValidationException("Bu binada '" + roomNo.trim() + "' numaralı oda zaten mevcut.");
        }
    }

    private static String normalizeDate(String date) {
        if (date == null || date.isBlank()) {
            return LocalDate.now().toString();
        }
        return LocalDate.parse(date.trim()).toString();
    }
}
