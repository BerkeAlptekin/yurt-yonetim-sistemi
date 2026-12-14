# Class Diyagramı — PRJ-2: Yurt Yönetim Sistemi

Bu belge, projedeki **2 Abstract Class** (`AbstractUser`, `AbstractRoom`) ve **6 Tasarım Desenini** (`Singleton`, `Factory`, `Strategy`, `Facade`, `State`, `Observer`) son `com.yurt.*` kaynak koduyla birebir uyumlu biçimde özetler. (2. Kişi modülünün draw.io PDF diyagramı için bkz. [`docs/class-diagram.pdf`](../class-diagram.pdf).)

```mermaid
classDiagram
    %% === 1. Abstract Class 1 & Factory (1. Kişi) ===
    class AbstractUser {
        <<abstract>>
        -int id
        -String kullaniciAdi
        -String ad
        -String soyad
        -String email
        -String telefon
        -String sifre
        -boolean aktif
        +getRole()* Role
        +getAllowedScreens()* List~ScreenType~
        +canAccessScreen(ScreenType) boolean
    }
    class Ogrenci {
        -int ogrenciId
        -String ogrenciNo
        -String adres
        -String bolum
        +getRole() Role
        +getAllowedScreens() List~ScreenType~
    }
    class YurtPersoneli {
        -int personelId
        -String personelNo
        -String unvan
        +getRole() Role
        +getAllowedScreens() List~ScreenType~
    }
    AbstractUser <|-- Ogrenci
    AbstractUser <|-- YurtPersoneli

    class UserFactory {
        <<Factory>>
        +createUser(Role, UserCreationData)$ AbstractUser
        +createUser(String, UserCreationData)$ AbstractUser
    }
    UserFactory ..> Ogrenci : creates
    UserFactory ..> YurtPersoneli : creates

    %% === 2. Singleton (1. Kişi) ===
    class DatabaseConnection {
        <<Singleton>>
        -DatabaseConnection instance$
        +getInstance()$ DatabaseConnection
        +getConnection() Connection
        +initializeDatabase(boolean) void
    }
    class SessionManager {
        <<Singleton>>
        -SessionManager instance$
        -AbstractUser currentUser
        +getInstance()$ SessionManager
        +login(AbstractUser) void
        +logout() void
        +canAccess(ScreenType) boolean
    }
    SessionManager o-- AbstractUser

    %% === 3. Abstract Class 2, Strategy & Facade (2. Kişi) ===
    class AbstractRoom {
        <<abstract>>
        -int id
        -String odaNo
        -String bina
        -int kapasite
        -String ozellikler
        +getRoomType()* String
        +getRoomTypeCode()* String
        +hasAvailableCapacity(int) boolean
        +getOccupancyPercent(int) int
    }
    class StandartOda {
        +getRoomType() String
        +getRoomTypeCode() String
    }
    class OzelOda {
        +getRoomType() String
        +getRoomTypeCode() String
    }
    AbstractRoom <|-- StandartOda
    AbstractRoom <|-- OzelOda

    class SearchStrategy~T~ {
        <<interface>>
        +search(List~T~, String) List~T~
        +getStrategyName() String
    }
    class SearchByRoomNoStrategy
    class SearchByBuildingStrategy
    class SearchStudentByNameStrategy
    class SearchStudentByNoStrategy
    class SearchStudentByRoomStrategy
    SearchStrategy <|.. SearchByRoomNoStrategy
    SearchStrategy <|.. SearchByBuildingStrategy
    SearchStrategy <|.. SearchStudentByNameStrategy
    SearchStrategy <|.. SearchStudentByNoStrategy
    SearchStrategy <|.. SearchStudentByRoomStrategy

    class RoomSearchContext {
        -SearchStrategy~AbstractRoom~ strategy
        +setStrategy(SearchStrategy~AbstractRoom~) void
        +executeSearch(List~AbstractRoom~, String) List~AbstractRoom~
    }
    RoomSearchContext o-- SearchStrategy

    class PlacementFacade {
        <<Facade>>
        -RoomDAO roomDAO
        -PlacementDAO placementDAO
        -StudentDAO studentDAO
        -RoomSearchContext searchContext
        +placeStudent(int, int, String, String) PlacementRecord
        +changeRoom(int, int, String, String) PlacementRecord
        +searchRooms(SearchStrategy~AbstractRoom~, String) List~AbstractRoom~
        +getOwnRoommates() List~RoommateInfo~
    }
    PlacementFacade --> RoomSearchContext
    PlacementFacade --> AbstractRoom

    %% === 4. State & Observer (3. Kişi) ===
    class LeaveRequestState {
        <<interface>>
        +approve(LeaveRequest, String) void
        +reject(LeaveRequest, String) void
        +getStatus() String
    }
    class PendingState
    class ApprovedState
    class RejectedState
    LeaveRequestState <|.. PendingState
    LeaveRequestState <|.. ApprovedState
    LeaveRequestState <|.. RejectedState

    class LeaveRequest {
        -int id
        -int studentId
        -LocalDate startDate
        -LocalDate endDate
        -LeaveRequestState state
        +approve(String) void
        +reject(String) void
    }
    LeaveRequest o-- LeaveRequestState

    class LeaveObserver {
        <<interface>>
        +update(LeaveRequest) void
    }
    class DatabaseNotificationObserver
    class StudentLeaveObserver
    class StaffLeaveObserver
    LeaveObserver <|.. DatabaseNotificationObserver
    LeaveObserver <|.. StudentLeaveObserver
    LeaveObserver <|.. StaffLeaveObserver

    class NotificationManager {
        -List~LeaveObserver~ observers
        +addObserver(LeaveObserver) void
        +notifyObservers(LeaveRequest) void
    }
    NotificationManager o-- LeaveObserver

    class LeaveHistoryProvider {
        <<interface>>
        +getLeaveHistoryByStudentId(int) List~LeaveHistoryRecord~
    }
    class LeaveService
    LeaveHistoryProvider <|.. LeaveService
    LeaveService --> NotificationManager
    LeaveService --> LeaveRequest
```
