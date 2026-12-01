# Package Diagram — Blood Donor Finder

```mermaid
flowchart TB
    MainPkg["com.blooddonorfinder\n(Main)"]
    UiPkg["com.blooddonorfinder.ui\n(LoginFrame, DashboardFrame, DonorRegistrationFrame,\nSearchDonorFrame, DonorProfileFrame,\nBloodRequestFrame, MyRequestsFrame, AdminFrame)"]
    ServicePkg["com.blooddonorfinder.service\n(DonorService, RequestService)"]
    ModelPkg["com.blooddonorfinder.model\n(Person, Donor, Admin,\nBloodRequest, DonationRequest, Manageable)"]
    UtilPkg["com.blooddonorfinder.util\n(FileManager)"]
    ExPkg["com.blooddonorfinder.exception\n(InvalidInputException, DonorNotFoundException)"]

    MainPkg --> UiPkg
    MainPkg --> ServicePkg
    MainPkg --> UtilPkg

    UiPkg --> ServicePkg
    UiPkg --> ModelPkg
    UiPkg --> UtilPkg
    UiPkg --> ExPkg

    ServicePkg --> ModelPkg
    ServicePkg --> UtilPkg
    ServicePkg --> ExPkg

    UtilPkg --> ModelPkg
    ModelPkg --> ExPkg
```
