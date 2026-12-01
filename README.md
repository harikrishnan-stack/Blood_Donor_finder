# Blood Donor Finder

> **Course:** 22IT321 Object Oriented Programming (College Mini-Project)
> **Academic Disclaimer:** This application is an academic blood donor directory and request management system. It is **not** a medical matching, blood compatibility testing, or transfusion approval system. Actual blood donation must always be coordinated and screened by qualified medical professionals.

---

## 1. Project Overview

**Blood Donor Finder** is a desktop Java Swing (`JFrame`) application built with pure **JDK 17+** (no external libraries, no database server, and no web framework). It provides a lightweight directory where users can register as blood donors, search for available donors by blood group and city, manage their donor profiles, and log or cancel blood requests, while administrators oversee donor records and blood request statuses.

### Users / Roles
- **Customer / User (and Donor):** Signs in with full name and a 10-digit phone number to register as a donor, search available donors, update or delete a donor profile, submit blood requests, and view or cancel submitted requests.
- **Admin:** Signs in using the administrator password (`admin123`) to view all registered donors (available and unavailable), add/update/remove donors, search donors, and update blood request statuses (`Pending`, `Approved`, `Fulfilled`, `Cancelled`).

### Technologies Used
- **Language:** Pure Java (JDK 17+)
- **GUI Toolkit:** Java Swing & AWT (`JFrame`, `JPanel`, `JTable`, `JButton`, `JTextField`, `JComboBox`, `JOptionPane`, `SwingWorker`)
- **Storage:** Local UTF-8 CSV text files (`data/donors.txt`, `data/requests.txt`, `data/users.txt`)
- **Build & Packaging:** `javac` and `jar` (no Maven or Gradle)

---

## 2. Features

1. **Role-Based Login (`LoginFrame`)**
   - Switch between `Customer / User` (name + 10-digit phone number) and `Admin` (fixed password: `admin123`).
   - Validates inputs and records user logins in `data/users.txt`.
2. **Donor Registration (`DonorRegistrationFrame`)**
   - Auto-generates unique Donor IDs (`DNR-1001`, `DNR-1002`, ...).
   - Captures full name, age (`18–65`), gender, blood group (`A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`), 10-digit phone number, city, and availability (`Available` / `Not Available`).
   - Prevents duplicate donor registrations with the same phone number.
3. **Find Blood Donors (`SearchDonorFrame`)**
   - Filters donors by blood group and/or city in a `JTable`.
   - Displays Donor ID, donor name, blood group, city, phone number, and availability.
   - Displays **only donors marked as `Available`** and notifies the user when no match exists.
4. **Donor Profile Management (`DonorProfileFrame`)**
   - Loads a donor profile by Donor ID or phone number.
   - Supports editing donor information, toggling availability status, and deleting a profile with confirmation.
5. **Blood Request Submission (`BloodRequestFrame`)**
   - Auto-generates unique Request IDs (`REQ-1001`, `REQ-1002`, ...).
   - Collects patient name, required blood group, hospital name, city, contact number, and required blood units (`1–20`).
   - Saves requests to `data/requests.txt` and displays a confirmation dialog.
6. **My Requests (`MyRequestsFrame`)**
   - Displays requests submitted by the signed-in user in a `JTable`.
   - Allows selecting a request and cancelling it (`Status -> Cancelled`).
7. **Admin Panel (`AdminFrame`)**
   - **Manage Donors tab:** View all donors (including `Not Available`), search by blood group and city, and add, update, or remove donor records.
   - **Manage Blood Requests tab:** View all requests and update status (`Pending`, `Approved`, `Fulfilled`, `Cancelled`).

---

## 3. Architecture

The application follows a clean four-layer desktop architecture:

**UI (`ui`) -> Service (`service`) -> Model (`model`) -> FileManager / Data (`util` + `data/`)**

```mermaid
flowchart LR
    UI["UI Layer (Swing JFrames)\nLoginFrame, DashboardFrame,\nDonorRegistrationFrame, SearchDonorFrame,\nDonorProfileFrame, BloodRequestFrame,\nMyRequestsFrame, AdminFrame"]
    Service["Service Layer\nDonorService, RequestService"]
    Model["Model Layer\nPerson, Donor, Admin,\nBloodRequest, DonationRequest,\nManageable<T>"]
    Util["Persistence Layer\nFileManager"]
    Data[("CSV Storage\ndata/donors.txt\ndata/requests.txt\ndata/users.txt")]
    Ex["Exceptions\nInvalidInputException\nDonorNotFoundException"]

    UI --> Service
    UI --> Model
    UI --> Ex
    Service --> Model
    Service --> Util
    Service --> Ex
    Util --> Model
    Util --> Data
```

### Package Responsibilities
| Package | Responsibility |
| :--- | :--- |
| `com.blooddonorfinder` | Entry point (`Main.java`) that initializes persistence/services, registers a shutdown hook, and launches `LoginFrame` on the Swing EDT. |
| `com.blooddonorfinder.model` | Encapsulated domain classes (`Person`, `Donor`, `Admin`, `BloodRequest`, `DonationRequest`) and the `Manageable<T>` contract. |
| `com.blooddonorfinder.service` | Business logic, input validation, duplicate prevention, overloaded donor search, collections (`ArrayList` + `HashMap`), and synchronized CRUD operations (`DonorService`, `RequestService`). |
| `com.blooddonorfinder.util` | CSV file initialization, RFC-safe CSV parsing/escaping, loading, and saving (`FileManager`). |
| `com.blooddonorfinder.exception` | Custom checked exceptions (`InvalidInputException`, `DonorNotFoundException`). |
| `com.blooddonorfinder.ui` | All 8 Java Swing `JFrame` windows with event listeners and `SwingWorker` background saving. |

---

## 4. Implementation Details

### Main Classes Overview
- **`Main`**: Instantiates `FileManager`, `DonorService`, and `RequestService`, attaches a JVM shutdown hook to persist data, and opens `LoginFrame` via `SwingUtilities.invokeLater`.
- **`Person`, `Donor`, `Admin`**: `Person` is an abstract base class holding `id`, `name`, and `phoneNumber` with abstract `getRole()`. `Donor` adds `age`, `gender`, `bloodGroup`, `city`, and `available`; `Admin` adds `username`.
- **`BloodRequest`, `DonationRequest`**: `BloodRequest` is an abstract base class holding request metadata (`requestId`, `patientName`, `requiredBloodGroup`, `hospitalName`, `city`, `contactNumber`, `unitsRequired`, `status`, `requestedByPhone`) with abstract `getRequestType()`. `DonationRequest` adds `createdDate`.
- **`Manageable<T>`**: Generic CRUD interface (`add`, `update`, `delete`, `findById`, `getAll`) implemented by both `DonorService` and `RequestService`.
- **`DonorService`**: Maintains an `ArrayList<Donor>` for ordered display and a `HashMap<String, Donor>` keyed by uppercase Donor ID for fast lookup. Provides overloaded `searchDonors(...)` methods and validation helpers.
- **`RequestService`**: Maintains an `ArrayList<BloodRequest>` and `HashMap<String, BloodRequest>` keyed by uppercase Request ID. Handles request creation, user-filtered listing, cancellation, and admin status updates.
- **`FileManager`**: Manages `data/donors.txt`, `data/requests.txt`, and `data/users.txt`. Creates missing directories/files with CSV headers on startup and uses `try/catch/finally` for safe stream closing.

### Core Workflows
- **Donor Registration:** `DonorRegistrationFrame` validates inputs on the EDT, then runs `donorService.registerDonor(...)` inside a `SwingWorker`. `DonorService` checks duplicate phone numbers, generates `DNR-XXXX`, updates `donorList` and `donorMap`, and writes `data/donors.txt`.
- **Donor Search:** `SearchDonorFrame` attaches an `ItemListener` to the blood group combo box and an `ActionListener` to `Search`. Public searches call `searchDonors(bloodGroup)` or `searchDonors(bloodGroup, city)` which delegate to `searchDonors(bloodGroup, city, true)` so only `Available` donors appear.
- **Blood Request & Cancellation:** `BloodRequestFrame` validates patient, hospital, city, 10-digit contact, and unit count (`1–20`), then saves a `DonationRequest` with status `Pending` via `SwingWorker`. In `MyRequestsFrame`, selecting a row via `ListSelectionListener` enables `Cancel Selected Request`, which sets the status to `Cancelled` and persists `data/requests.txt`.
- **Donor Profile Update & Deletion:** `DonorProfileFrame` loads a donor by ID or phone, allows editing fields or toggling availability, and supports deleting the profile after a `JOptionPane` confirmation prompt.
- **Admin Operations:** `AdminFrame` displays all donors (regardless of availability) and all blood requests across two tabs, allowing full donor CRUD, donor filtering, and request status updates.

### Data Storage & CSV Formats
Data files are stored under `data/` in UTF-8 CSV format (fields containing commas or quotes are automatically quoted and escaped). Missing files are automatically created with their header row at startup, loaded into memory, and written back on every change and window close.

- **`data/donors.txt`**
  ```csv
  donorId,fullName,age,gender,bloodGroup,phoneNumber,city,available
  DNR-1001,Arun Kumar,24,Male,O+,9876543210,Chennai,Available
  DNR-1004,Divya Bharathi,22,Female,AB+,9654321098,Chennai,Not Available
  ```
- **`data/requests.txt`**
  ```csv
  requestId,patientName,requiredBloodGroup,hospitalName,city,contactNumber,unitsRequired,status,requestedByPhone,createdDate
  REQ-1001,Ramesh Krishnan,O+,Apollo Hospital,Chennai,9876500112,2,Pending,9876500112,2026-12-01
  ```
- **`data/users.txt`**
  ```csv
  name,phoneNumber,lastLogin
  Ramesh,9876500112,2026-12-01
  ```

### Threading, Synchronization & Exception Handling
- **Threading (`SwingWorker`):** `DonorRegistrationFrame`, `DonorProfileFrame`, `BloodRequestFrame`, `MyRequestsFrame`, and `AdminFrame` execute persistence operations in `SwingWorker.doInBackground()` and show results/errors in `done()`, preventing UI freezes.
- **Synchronization:** Mutating service methods (`add`, `update`, `delete`, `cancelRequest`, `updateRequestStatus`, `saveToFile`) and `FileManager` read/write methods are marked `synchronized` for thread-safe access.
- **Exception Handling:** Validation errors throw `InvalidInputException`, and missing record lookups throw `DonorNotFoundException`. File I/O uses `try/catch/finally` blocks to ensure `BufferedReader` and `BufferedWriter` streams are always closed, while UI frames present user-friendly `JOptionPane` error dialogs.

---

## 5. OOP Concepts

| Concept | File(s) | Class / Method | Usage |
| :--- | :--- | :--- | :--- |
| **Encapsulation** | `Person.java`, `Donor.java`, `Admin.java`, `BloodRequest.java`, `DonationRequest.java` | All domain classes | Private fields exposed only via getters and setters. |
| **Abstraction** | `Person.java`, `BloodRequest.java`, `Manageable.java` | `abstract Person`, `abstract BloodRequest`, `interface Manageable<T>` | Abstract base classes define abstract behavior (`getRole()`, `getRequestType()`); `Manageable<T>` defines CRUD operations. |
| **Inheritance** | `Donor.java`, `Admin.java`, `DonationRequest.java` | `Donor extends Person`, `Admin extends Person`, `DonationRequest extends BloodRequest` | Subclasses inherit shared fields and methods from parent abstract classes. |
| **Polymorphism (Overriding)** | `Donor.java`, `Admin.java`, `DonationRequest.java` | `getRole()`, `getRequestType()` | Subclasses provide specialized implementations of abstract parent methods. |
| **Polymorphism (Overloading)** | `DonorService.java` | `searchDonors(String)`, `searchDonors(String, String)`, `searchDonors(String, String, boolean)` | Same method name with different parameter lists for flexible filtering. |
| **Exception Handling** | `InvalidInputException.java`, `DonorNotFoundException.java`, `FileManager.java`, `ui/*.java` | Custom checked exceptions + `try/catch/finally` | Enforces validation, reports missing records, closes I/O streams, and shows `JOptionPane` errors. |
| **Threading & Synchronization** | `ui/*.java`, `DonorService.java`, `RequestService.java`, `FileManager.java` | `SwingWorker`, `synchronized` | Offloads file saves from the EDT and synchronizes shared state/file access. |
| **File Handling** | `FileManager.java` | `loadDonors()`, `saveDonors()`, `loadRequests()`, `saveRequests()` | UTF-8 CSV persistence with automatic file creation and shutdown saving. |
| **Collections** | `DonorService.java`, `RequestService.java` | `ArrayList<Donor>`, `HashMap<String, Donor>`, `ArrayList<BloodRequest>`, `HashMap<String, BloodRequest>` | Ordered lists for tables combined with fast ID-based map lookups. |
| **Event Handling** | `ui/*.java` | `ActionListener`, `ItemListener`, `WindowListener`, `ListSelectionListener` | Responds to button clicks, dropdown/radio selections, table row selections, and window close. |

---

## 6. How to Run

### Prerequisites
- **Java Development Kit (JDK) 17 or higher** (`javac` and `java` available on `PATH`).
- **Admin Password:** `admin123`

### Windows PowerShell
```powershell
# 1. Create output directory
New-Item -ItemType Directory -Force out | Out-Null

# 2. Compile all Java source files into out/
$sources = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -d out $sources

# 3. Run directly from compiled classes
java -cp out com.blooddonorfinder.Main

# 4. Build runnable JAR
"Main-Class: com.blooddonorfinder.Main" | Out-File -Encoding ascii MANIFEST.MF
jar cfm BloodDonorFinder.jar MANIFEST.MF -C out .

# 5. Run the packaged JAR
java -jar BloodDonorFinder.jar
```
Or simply run the included Windows batch script:
```powershell
.\run.bat
```

### Linux / macOS (Bash)
```bash
# 1. Create output directory and compile
mkdir -p out
find src -name "*.java" > sources.txt
javac -d out @sources.txt
rm -f sources.txt

# 2. Run directly from compiled classes
java -cp out com.blooddonorfinder.Main

# 3. Build runnable JAR
printf "Main-Class: com.blooddonorfinder.Main\n" > MANIFEST.MF
jar cfm BloodDonorFinder.jar MANIFEST.MF -C out .

# 4. Run the packaged JAR
java -jar BloodDonorFinder.jar
```
Or run the included shell script:
```bash
chmod +x run.sh
./run.sh
```

---

## 7. Folder Structure

```text
Blood_Donor_finder/
├── .gitignore
├── BloodDonorFinder.jar
├── MANIFEST.MF
├── README.md
├── run.bat
├── run.sh
├── data/
│   ├── donors.txt
│   ├── requests.txt
│   └── users.txt
├── docs/
│   ├── class_diagram.md
│   ├── oop_concepts.md
│   ├── package_diagram.md
│   ├── requirements.md
│   ├── sample_output.md
│   └── screenshots/
│       ├── 01_login_screen.png
│       ├── 02_user_dashboard.png
│       ├── 03_donor_registration.png
│       ├── 04_donor_search.png
│       ├── 05_search_results.png
│       ├── 06_blood_request_form.png
│       ├── 07_request_confirmation.png
│       ├── 08_my_requests.png
│       ├── 09_admin_login.png
│       ├── 10_admin_panel.png
│       ├── 11_admin_donor_management.png
│       ├── 12_admin_request_management.png
│       ├── 13_error_dialog.png
│       └── 14_donor_profile.png
├── report/
├── src/
│   └── com/
│       └── blooddonorfinder/
│           ├── Main.java
│           ├── exception/
│           │   ├── DonorNotFoundException.java
│           │   └── InvalidInputException.java
│           ├── model/
│           │   ├── Admin.java
│           │   ├── BloodRequest.java
│           │   ├── DonationRequest.java
│           │   ├── Donor.java
│           │   ├── Manageable.java
│           │   └── Person.java
│           ├── service/
│           │   ├── DonorService.java
│           │   └── RequestService.java
│           ├── ui/
│           │   ├── AdminFrame.java
│           │   ├── BloodRequestFrame.java
│           │   ├── DashboardFrame.java
│           │   ├── DonorProfileFrame.java
│           │   ├── DonorRegistrationFrame.java
│           │   ├── LoginFrame.java
│           │   ├── MyRequestsFrame.java
│           │   └── SearchDonorFrame.java
│           └── util/
│               └── FileManager.java
└── tools/
    ├── CaptureScreens.java
    └── TestRunner.java
```

---

## 8. Screenshots

| Login Screen | User Dashboard |
| :---: | :---: |
| ![Login Screen](docs/screenshots/01_login_screen.png) | ![User Dashboard](docs/screenshots/02_user_dashboard.png) |

| Donor Registration | Donor Search & Results |
| :---: | :---: |
| ![Donor Registration](docs/screenshots/03_donor_registration.png) | ![Search Results](docs/screenshots/05_search_results.png) |

| Blood Request Form | Request Confirmation |
| :---: | :---: |
| ![Blood Request Form](docs/screenshots/06_blood_request_form.png) | ![Request Confirmation](docs/screenshots/07_request_confirmation.png) |

| My Requests | Donor Profile Management |
| :---: | :---: |
| ![My Requests](docs/screenshots/08_my_requests.png) | ![Donor Profile](docs/screenshots/14_donor_profile.png) |

| Admin Login | Admin Donor Management |
| :---: | :---: |
| ![Admin Login](docs/screenshots/09_admin_login.png) | ![Admin Donor Management](docs/screenshots/11_admin_donor_management.png) |

| Admin Request Management | Validation Error Dialog |
| :---: | :---: |
| ![Admin Request Management](docs/screenshots/12_admin_request_management.png) | ![Error Dialog](docs/screenshots/13_error_dialog.png) |
