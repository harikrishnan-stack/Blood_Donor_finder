# Software Requirements Specification — Blood Donor Finder

> **Academic Disclaimer:** Blood Donor Finder is an academic donor directory and blood request management application built for the course **22IT321 Object Oriented Programming**. It is not a medical matching, compatibility testing, or transfusion approval system. Actual donation must be coordinated and screened by qualified medical professionals.

---

## 1. Actors

| Actor | Description |
| :--- | :--- |
| **User** | Signs in with name and 10-digit phone number to search donors, submit blood requests, view/cancel requests, or register as a donor. |
| **Donor** | A user who registers their blood group, city, contact details, and availability status in the directory and manages their profile. |
| **Admin** | System administrator authenticating with the admin password (`admin123`) to view, add, update, search, and remove donor records and update blood request statuses. |

---

## 2. Functional Requirements

| ID | Requirement | Description |
| :--- | :--- | :--- |
| **FR-01** | **User & Admin Login** | The application provides a Login window (`LoginFrame`) allowing users to enter their name and 10-digit phone number, or administrators to sign in using the password `admin123`. |
| **FR-02** | **Donor Registration** | Users can register as donors with an auto-generated Donor ID (`DNR-XXXX`), full name, age (18–65), gender, blood group (`A+` through `O-`), 10-digit phone number, city, and availability (`Available` / `Not Available`). All fields are validated and saved to `data/donors.txt`. |
| **FR-03** | **Search Blood Donors** | Users can search donors by blood group and/or city. Results appear in a `JTable` showing Donor ID, name, blood group, city, phone number, and availability. Only `Available` donors are shown; an informational message is displayed when no match exists. |
| **FR-04** | **View Donor Profile** | Users can load a registered donor profile using Donor ID or phone number and view all stored fields. |
| **FR-05** | **Update Donor Profile & Availability** | Users can edit donor details (name, age, gender, blood group, phone, city), toggle availability status, or delete the donor profile with confirmation. |
| **FR-06** | **Submit Blood Request** | Users can submit a blood request with patient name, required blood group, hospital name, city, contact number, and required units (1–20). A unique Request ID (`REQ-XXXX`) is generated, saved to `data/requests.txt`, and confirmed via dialog. |
| **FR-07** | **View & Cancel My Requests** | Users can view their submitted blood requests in a table, select a row, and cancel a pending/approved request, updating its status to `Cancelled` in `data/requests.txt`. |
| **FR-08** | **Admin Donor Management** | Administrators can view all donors (including `Not Available`), search by blood group/city, and add, update, or remove donor records. |
| **FR-09** | **Admin Request Management** | Administrators can view all submitted blood requests and update request status (`Pending`, `Approved`, `Fulfilled`, `Cancelled`). |

---

## 3. Non-Functional Requirements

| Category | Requirement |
| :--- | :--- |
| **Usability** | Clean Java Swing GUI with consistent `SansSerif` typography, uniform button styling, clear validation dialogs, and intuitive dashboard navigation. |
| **Reliability** | Input validation prevents invalid ages, malformed phone numbers, duplicate donor phone registrations, and invalid unit counts. Custom exceptions (`InvalidInputException`, `DonorNotFoundException`) handle errors gracefully. |
| **Maintainability** | Modular layered package architecture separating UI (`ui`), business logic (`service`), domain models (`model`), persistence (`util`), and exceptions (`exception`). |
| **Performance** | File save operations run asynchronously via `SwingWorker` so the Swing Event Dispatch Thread (EDT) remains responsive without UI freezes. |
| **Data Persistence** | All donor, request, and user-login records are stored in UTF-8 CSV text files (`data/donors.txt`, `data/requests.txt`, `data/users.txt`), auto-created if missing, loaded on startup, and saved on every mutation and application close. |
| **Input Validation** | Strict checks enforce non-empty names, numeric age `18..65`, valid blood group enum values, 10-digit phone numbers, and `1..20` blood units. |

---

## 4. Use Cases

### UC-01: Login
- **ID:** UC-01
- **Name:** Login
- **Actor:** User / Admin
- **Precondition:** Application is launched and `LoginFrame` is displayed.
- **Main Flow:**
  1. Actor selects `Customer / User` or `Admin`.
  2. For User: enters full name and 10-digit phone number and clicks `Login`.
  3. System validates name and phone number, records login in `data/users.txt`, and opens `DashboardFrame`.
- **Alternate Flow:**
  - *A1 (Admin Login):* Actor selects `Admin`, enters `admin123`, clicks `Login`, and `AdminFrame` opens.
  - *A2 (Invalid Credentials/Input):* System displays a `JOptionPane` validation or authentication error and remains on `LoginFrame`.
- **Postcondition:** Actor is authenticated and navigated to the appropriate dashboard (`DashboardFrame` or `AdminFrame`).

### UC-02: Donor Registration
- **ID:** UC-02
- **Name:** Donor Registration
- **Actor:** User / Donor
- **Precondition:** User is logged in on `DashboardFrame`.
- **Main Flow:**
  1. User clicks `Register as Blood Donor` to open `DonorRegistrationFrame`.
  2. System displays an auto-generated Donor ID (`DNR-XXXX`).
  3. User fills Full Name, Age, Gender, Blood Group, Phone Number, City, and Availability and clicks `Register Donor`.
  4. System validates fields, checks for duplicate phone numbers, adds the `Donor` object, and persists `data/donors.txt` via `SwingWorker`.
  5. System displays confirmation with the assigned Donor ID.
- **Alternate Flow:**
  - *A1 (Validation/Duplicate Error):* System catches `InvalidInputException` and displays an error dialog without saving.
- **Postcondition:** New donor record is stored in memory and saved in `data/donors.txt`.

### UC-03: Search Blood Donors
- **ID:** UC-03
- **Name:** Search Blood Donors
- **Actor:** User
- **Precondition:** User is on `DashboardFrame` and clicks `Find Blood Donors`.
- **Main Flow:**
  1. `SearchDonorFrame` opens displaying all `Available` donors.
  2. User selects a Blood Group (`All` or specific group) and/or enters a City, then clicks `Search`.
  3. System queries `DonorService.searchDonors(...)` filtering only `Available` donors.
  4. Matching records are rendered in the `JTable`.
- **Alternate Flow:**
  - *A1 (No Match):* Table is cleared, status label updates, and an informational dialog notifies the user that no matching available donors were found.
- **Postcondition:** User views matching available donor contact details.

### UC-04: View Donor Profile
- **ID:** UC-04
- **Name:** View Donor Profile
- **Actor:** Donor / User
- **Precondition:** User clicks `Donor Profile Management` on `DashboardFrame`.
- **Main Flow:**
  1. User enters a Donor ID or 10-digit phone number and clicks `Load Profile` (auto-loaded if logged-in phone matches a donor).
  2. System locates the `Donor` via `DonorService.findByIdOrPhone(...)` and populates all fields.
- **Alternate Flow:**
  - *A1 (Not Found):* System catches `DonorNotFoundException` and shows an error dialog.
- **Postcondition:** Donor details are displayed for viewing or editing.

### UC-05: Update Donor Details
- **ID:** UC-05
- **Name:** Update Donor Details
- **Actor:** Donor / User
- **Precondition:** A valid donor profile is loaded in `DonorProfileFrame` (UC-04).
- **Main Flow:**
  1. Donor modifies fields (name, age, gender, blood group, phone, city, availability) or clicks `Toggle Availability`.
  2. Donor clicks `Update Profile`.
  3. System validates inputs, updates the `Donor` in `DonorService`, and saves via `SwingWorker`.
  4. System shows confirmation dialog.
- **Alternate Flow:**
  - *A1 (Delete Profile):* Donor clicks `Delete Profile`, confirms in `JOptionPane`, and record is removed from memory and `data/donors.txt`.
  - *A2 (Validation Error):* Invalid fields trigger `InvalidInputException` dialog.
- **Postcondition:** Updated or deleted donor state is persisted in `data/donors.txt`.

### UC-06: Submit Blood Request
- **ID:** UC-06
- **Name:** Submit Blood Request
- **Actor:** User
- **Precondition:** User is signed in and clicks `Submit Blood Request` on `DashboardFrame`.
- **Main Flow:**
  1. `BloodRequestFrame` displays an auto-generated Request ID (`REQ-XXXX`).
  2. User enters Patient Name, Required Blood Group, Hospital Name, City, Contact Number, and Required Units.
  3. User clicks `Submit Request`.
  4. System validates fields, creates a `DonationRequest` with status `Pending`, and saves to `data/requests.txt` via `SwingWorker`.
  5. System displays a request confirmation dialog with the Request ID.
- **Alternate Flow:**
  - *A1 (Invalid Input):* System catches `InvalidInputException` and displays an error dialog.
- **Postcondition:** Blood request is stored in `data/requests.txt` with `Pending` status.

### UC-07: Cancel Blood Request
- **ID:** UC-07
- **Name:** Cancel Blood Request
- **Actor:** User
- **Precondition:** User has submitted at least one blood request and opens `MyRequestsFrame`.
- **Main Flow:**
  1. `MyRequestsFrame` loads requests associated with the user's phone number into a `JTable`.
  2. User selects a `Pending` or `Approved` request row (`ListSelectionListener` enables `Cancel Selected Request`).
  3. User clicks `Cancel Selected Request` and confirms cancellation.
  4. System updates status to `Cancelled`, persists `data/requests.txt` via `SwingWorker`, and refreshes the table.
- **Alternate Flow:**
  - *A1 (Already Cancelled or Fulfilled):* Cancel button remains disabled or `RequestService.cancelRequest(...)` throws `InvalidInputException`.
- **Postcondition:** Request status is persisted as `Cancelled`.

### UC-08: Admin Manage Donors
- **ID:** UC-08
- **Name:** Admin Manage Donors
- **Actor:** Admin
- **Precondition:** Admin is authenticated in `AdminFrame` (`Manage Donors` tab).
- **Main Flow:**
  1. Admin views all registered donors (both `Available` and `Not Available`) in the `JTable`.
  2. Admin optionally filters by Blood Group and City, or selects a row to populate the editor form.
  3. Admin clicks `Add Donor`, `Update Donor`, or `Remove Donor`.
  4. System validates, executes via `DonorService` and `SwingWorker`, updates `data/donors.txt`, and refreshes the table.
- **Alternate Flow:**
  - *A1 (No Row Selected / Invalid Input):* System displays a warning or validation error dialog.
- **Postcondition:** Donor directory changes are reflected immediately and saved to disk.

### UC-09: Admin View Blood Requests
- **ID:** UC-09
- **Name:** Admin View Blood Requests
- **Actor:** Admin
- **Precondition:** Admin selects the `Manage Blood Requests` tab in `AdminFrame`.
- **Main Flow:**
  1. System displays all blood requests in the `JTable`.
  2. Admin selects a request row (`ListSelectionListener` populates Selected Request ID and current status).
  3. Admin chooses a new status (`Pending`, `Approved`, `Fulfilled`, `Cancelled`) and clicks `Update Status`.
  4. System updates status via `RequestService.updateRequestStatus(...)` inside a `SwingWorker`, persists `data/requests.txt`, and refreshes the table.
- **Alternate Flow:**
  - *A1 (No Row Selected):* System warns the admin to select a request row first.
- **Postcondition:** Updated request status is saved in `data/requests.txt`.
