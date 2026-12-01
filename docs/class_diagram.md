# Class Diagram — Blood Donor Finder

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class Person {
        <<abstract>>
        -String id
        -String name
        -String phoneNumber
        #Person(String id, String name, String phoneNumber)
        +getId() String
        +setId(String id) void
        +getName() String
        +setName(String name) void
        +getPhoneNumber() String
        +setPhoneNumber(String phoneNumber) void
        +getRole()* String
    }

    class Donor {
        -int age
        -String gender
        -String bloodGroup
        -String city
        -boolean available
        +Donor(String donorId, String fullName, int age, String gender, String bloodGroup, String phoneNumber, String city, boolean available)
        +getAge() int
        +setAge(int age) void
        +getGender() String
        +setGender(String gender) void
        +getBloodGroup() String
        +setBloodGroup(String bloodGroup) void
        +getCity() String
        +setCity(String city) void
        +isAvailable() boolean
        +setAvailable(boolean available) void
        +getAvailabilityText() String
        +getRole() String
        +toString() String
    }

    class Admin {
        -String username
        +Admin(String id, String name, String phoneNumber, String username)
        +getUsername() String
        +setUsername(String username) void
        +getRole() String
    }

    class BloodRequest {
        <<abstract>>
        -String requestId
        -String patientName
        -String requiredBloodGroup
        -String hospitalName
        -String city
        -String contactNumber
        -int unitsRequired
        -String status
        -String requestedByPhone
        #BloodRequest(String requestId, String patientName, String requiredBloodGroup, String hospitalName, String city, String contactNumber, int unitsRequired, String status, String requestedByPhone)
        +getRequestId() String
        +getPatientName() String
        +getRequiredBloodGroup() String
        +getHospitalName() String
        +getCity() String
        +getContactNumber() String
        +getUnitsRequired() int
        +getStatus() String
        +setStatus(String status) void
        +getRequestedByPhone() String
        +getRequestType()* String
    }

    class DonationRequest {
        -String createdDate
        +DonationRequest(String requestId, String patientName, String requiredBloodGroup, String hospitalName, String city, String contactNumber, int unitsRequired, String status, String requestedByPhone, String createdDate)
        +getCreatedDate() String
        +setCreatedDate(String createdDate) void
        +getRequestType() String
    }

    class Manageable~T~ {
        <<interface>>
        +add(T item) void
        +update(T item) void
        +delete(String id) void
        +findById(String id) T
        +getAll() List~T~
    }

    class DonorService {
        -ArrayList~Donor~ donorList
        -HashMap~String, Donor~ donorMap
        -FileManager fileManager
        -int nextIdCounter
        +DonorService(FileManager fileManager)
        +loadFromFile() void
        +generateNextDonorId() String
        +registerDonor(...) Donor
        +add(Donor donor) void
        +update(Donor updated) void
        +updateAvailability(String donorId, boolean available) void
        +delete(String donorId) void
        +findById(String donorId) Donor
        +findByIdOrPhone(String query) Donor
        +getAll() List~Donor~
        +searchDonors(String bloodGroup) List~Donor~
        +searchDonors(String bloodGroup, String city) List~Donor~
        +searchDonors(String bloodGroup, String city, boolean availableOnly) List~Donor~
        +saveToFile() void
    }

    class RequestService {
        -ArrayList~BloodRequest~ requestList
        -HashMap~String, BloodRequest~ requestMap
        -FileManager fileManager
        -int nextIdCounter
        +RequestService(FileManager fileManager)
        +loadFromFile() void
        +generateNextRequestId() String
        +createRequest(...) BloodRequest
        +add(BloodRequest item) void
        +update(BloodRequest item) void
        +updateRequestStatus(String requestId, String newStatus) void
        +cancelRequest(String requestId) void
        +delete(String requestId) void
        +findById(String requestId) BloodRequest
        +getAll() List~BloodRequest~
        +getRequestsByUserPhone(String userPhone) List~BloodRequest~
        +saveToFile() void
    }

    class FileManager {
        -File donorsFile
        -File requestsFile
        -File usersFile
        +FileManager()
        +FileManager(String donorsPath, String requestsPath, String usersPath)
        +ensureFilesExist() void
        +loadDonors() List~Donor~
        +saveDonors(List~Donor~ donors) void
        +loadRequests() List~BloodRequest~
        +saveRequests(List~BloodRequest~ requests) void
        +recordUserLogin(String name, String phone, String date) void
    }

    class InvalidInputException {
        +InvalidInputException(String message)
        +InvalidInputException(String message, Throwable cause)
    }

    class DonorNotFoundException {
        +DonorNotFoundException(String message)
    }

    class LoginFrame {
        -FileManager fileManager
        -DonorService donorService
        -RequestService requestService
        +LoginFrame(FileManager fileManager, DonorService donorService, RequestService requestService)
        +actionPerformed(ActionEvent e) void
        +itemStateChanged(ItemEvent e) void
    }

    class DashboardFrame {
        -FileManager fileManager
        -DonorService donorService
        -RequestService requestService
        -String userName
        -String userPhone
        +DashboardFrame(...)
        +actionPerformed(ActionEvent e) void
    }

    class DonorRegistrationFrame {
        -DonorService donorService
        +DonorRegistrationFrame(...)
        +actionPerformed(ActionEvent e) void
    }

    class SearchDonorFrame {
        -DonorService donorService
        +SearchDonorFrame(JFrame parent, DonorService donorService)
        +performSearch(boolean showEmptyDialog) void
        +itemStateChanged(ItemEvent e) void
        +actionPerformed(ActionEvent e) void
    }

    class DonorProfileFrame {
        -DonorService donorService
        -Donor loadedDonor
        +DonorProfileFrame(JFrame parent, DonorService donorService, String userPhone)
        +actionPerformed(ActionEvent e) void
    }

    class BloodRequestFrame {
        -RequestService requestService
        -String userPhone
        +BloodRequestFrame(JFrame parent, RequestService requestService, String userPhone)
        +actionPerformed(ActionEvent e) void
    }

    class MyRequestsFrame {
        -RequestService requestService
        -String userPhone
        +MyRequestsFrame(JFrame parent, RequestService requestService, String userPhone)
        +loadRequests() void
        +valueChanged(ListSelectionEvent e) void
        +actionPerformed(ActionEvent e) void
    }

    class AdminFrame {
        -FileManager fileManager
        -DonorService donorService
        -RequestService requestService
        -Admin admin
        +AdminFrame(FileManager fileManager, DonorService donorService, RequestService requestService, Admin admin)
        +actionPerformed(ActionEvent e) void
    }

    Person <|-- Donor
    Person <|-- Admin
    BloodRequest <|-- DonationRequest
    Manageable <|.. DonorService
    Manageable <|.. RequestService

    DonorService o-- Donor
    DonorService --> FileManager
    DonorService ..> InvalidInputException
    DonorService ..> DonorNotFoundException

    RequestService o-- BloodRequest
    RequestService --> DonationRequest
    RequestService --> FileManager
    RequestService ..> InvalidInputException
    RequestService ..> DonorNotFoundException

    Main ..> FileManager
    Main ..> DonorService
    Main ..> RequestService
    Main ..> LoginFrame

    LoginFrame ..> DashboardFrame
    LoginFrame ..> AdminFrame
    LoginFrame --> Admin
    DashboardFrame ..> DonorRegistrationFrame
    DashboardFrame ..> SearchDonorFrame
    DashboardFrame ..> DonorProfileFrame
    DashboardFrame ..> BloodRequestFrame
    DashboardFrame ..> MyRequestsFrame

    DonorRegistrationFrame --> DonorService
    SearchDonorFrame --> DonorService
    DonorProfileFrame --> DonorService
    BloodRequestFrame --> RequestService
    MyRequestsFrame --> RequestService
    AdminFrame --> DonorService
    AdminFrame --> RequestService
    AdminFrame --> Admin
```
