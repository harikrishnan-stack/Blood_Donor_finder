import com.blooddonorfinder.exception.DonorNotFoundException;
import com.blooddonorfinder.exception.InvalidInputException;
import com.blooddonorfinder.model.Admin;
import com.blooddonorfinder.model.BloodRequest;
import com.blooddonorfinder.model.Donor;
import com.blooddonorfinder.service.DonorService;
import com.blooddonorfinder.service.RequestService;
import com.blooddonorfinder.ui.AdminFrame;
import com.blooddonorfinder.ui.BloodRequestFrame;
import com.blooddonorfinder.ui.DashboardFrame;
import com.blooddonorfinder.ui.DonorProfileFrame;
import com.blooddonorfinder.ui.DonorRegistrationFrame;
import com.blooddonorfinder.ui.LoginFrame;
import com.blooddonorfinder.ui.MyRequestsFrame;
import com.blooddonorfinder.ui.SearchDonorFrame;
import com.blooddonorfinder.util.FileManager;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * End-to-end verification suite covering all 21 required functional and edge-case flows.
 */
public class TestRunner {

    private static int passed = 0;

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
        System.out.println("[PASS] " + name);
    }

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("bdf_test_");
        String donorsPath = tempDir.resolve("donors.txt").toString();
        String requestsPath = tempDir.resolve("requests.txt").toString();
        String usersPath = tempDir.resolve("users.txt").toString();

        FileManager fm = new FileManager(donorsPath, requestsPath, usersPath);
        check(new File(donorsPath).exists() && new File(requestsPath).exists() && new File(usersPath).exists(),
                "Auto-create missing data files");

        DonorService ds = new DonorService(fm);
        RequestService rs = new RequestService(fm);

        // 1. User login validation & record
        DonorService.validateName("Arjun", "Name");
        DonorService.validatePhone("9876543210", "Phone");
        fm.recordUserLogin("Arjun", "9876543210", "2026-12-01");
        check(new File(usersPath).length() > 0, "User login recorded in users.txt");

        // 2 & 3. Admin role & polymorphism
        Admin admin = new Admin("ADM-01", "System Admin", "0000000000", "admin");
        check("Admin".equals(admin.getRole()), "Admin.getRole() polymorphism");

        // 4. Register donors (available and unavailable)
        Donor d1 = ds.registerDonor("Ravi Kumar", "26", "Male", "O+", "9876543210", "Chennai", true);
        Donor d2 = ds.registerDonor("Sneha Rao", "29", "Female", "O+", "9876543211", "Madurai", false);
        Donor d3 = ds.registerDonor("Kiran Das", "32", "Male", "A+", "9876543212", "Chennai", true);
        check("Donor".equals(d1.getRole()), "Donor.getRole() polymorphism");
        check(d1.getId().startsWith("DNR-"), "Auto-generated Donor ID");

        // 5. Search by blood group
        List<Donor> oPos = ds.searchDonors("O+");
        check(oPos.size() == 1 && oPos.get(0).getId().equals(d1.getId()),
                "Search by blood group returns only available matching donors");

        // 6. Search by city
        List<Donor> chennai = ds.searchDonors("All", "Chennai");
        check(chennai.size() == 2, "Search by city returns all available donors in city");

        // 7. Search by blood group and city
        List<Donor> aPosChennai = ds.searchDonors("A+", "Chennai");
        check(aPosChennai.size() == 1 && aPosChennai.get(0).getId().equals(d3.getId()),
                "Search by blood group and city");

        // 8. Verify unavailable donor excluded
        check(ds.searchDonors("O+", "Madurai").isEmpty(),
                "Unavailable donors excluded from public search");

        // 9. No matching donor results
        check(ds.searchDonors("AB-", "Coimbatore").isEmpty(),
                "No matching donors returns empty list");

        // 10. Update donor information
        Donor d1Updated = new Donor(d1.getId(), "Ravi Kumar S", 27, "Male", "O+", "9876543210", "Coimbatore", true);
        ds.update(d1Updated);
        check("Coimbatore".equals(ds.findById(d1.getId()).getCity()), "Update donor profile");

        // 11. Change donor availability
        ds.updateAvailability(d1.getId(), false);
        check(!ds.findById(d1.getId()).isAvailable(), "Toggle donor availability to Not Available");
        ds.updateAvailability(d1.getId(), true);
        check(ds.findById(d1.getId()).isAvailable(), "Toggle donor availability back to Available");

        // 12. Delete donor
        ds.delete(d2.getId());
        boolean notFoundThrown = false;
        try {
            ds.findById(d2.getId());
        } catch (DonorNotFoundException ex) {
            notFoundThrown = true;
        }
        check(notFoundThrown, "Delete donor and verify DonorNotFoundException");

        // 13. Submit blood request (with comma in hospital name to test CSV safety)
        BloodRequest r1 = rs.createRequest("Meena Devi", "O+", "Apollo Hospital, Greams Road",
                "Chennai", "9123456789", "2", "9876543210");
        check(r1.getRequestId().startsWith("REQ-") && "Pending".equals(r1.getStatus()),
                "Submit blood request generates ID and Pending status");

        // 14. View submitted requests for user
        check(rs.getRequestsByUserPhone("9876543210").size() == 1,
                "View submitted requests by user phone");

        // 15. Cancel blood request
        rs.cancelRequest(r1.getRequestId());
        check("Cancelled".equals(rs.findById(r1.getRequestId()).getStatus()),
                "Cancel blood request updates status to Cancelled");

        // 16 & 17. Admin add, update, remove donor & update request status
        Donor adminAdded = ds.registerDonor("Deepak Nair", "30", "Male", "B+", "9988776655", "Trichy", true);
        BloodRequest r2 = rs.createRequest("Siva", "B+", "Kauvery Hospital", "Trichy", "9900112233", "1", "9900112233");
        rs.updateRequestStatus(r2.getRequestId(), "Approved");
        check("Approved".equals(rs.findById(r2.getRequestId()).getStatus()),
                "Admin update request status");
        ds.delete(adminAdded.getId());
        check(ds.getAll().size() == 2, "Admin remove donor");

        // 18. Validation & duplicate checks
        int invalidCatches = 0;
        try { ds.registerDonor("Test", "15", "Male", "O+", "9876543210", "Chennai", true); }
        catch (InvalidInputException e) { invalidCatches++; }
        try { ds.registerDonor("Test", "25", "Male", "O+", "12345", "Chennai", true); }
        catch (InvalidInputException e) { invalidCatches++; }
        try { ds.registerDonor("Test", "25", "Male", "Z+", "9876500001", "Chennai", true); }
        catch (InvalidInputException e) { invalidCatches++; }
        try { ds.registerDonor("Dup User", "25", "Male", "O+", "9876543210", "Chennai", true); }
        catch (InvalidInputException e) { invalidCatches++; }
        try { rs.createRequest("Patient", "O+", "Hospital", "City", "abc", "1", "9876543210"); }
        catch (InvalidInputException e) { invalidCatches++; }
        try { rs.createRequest("Patient", "O+", "Hospital", "City", "9876543210", "0", "9876543210"); }
        catch (InvalidInputException e) { invalidCatches++; }
        check(invalidCatches == 6, "All invalid input and duplicate checks throw InvalidInputException");

        // 19 & 20. Reopen persistence verification (reload from CSV files)
        FileManager fmReload = new FileManager(donorsPath, requestsPath, usersPath);
        DonorService dsReload = new DonorService(fmReload);
        RequestService rsReload = new RequestService(fmReload);
        check(dsReload.getAll().size() == 2, "Donors persist across restart");
        check(rsReload.getAll().size() == 2, "Requests persist across restart");
        check("Apollo Hospital, Greams Road".equals(rsReload.findById(r1.getRequestId()).getHospitalName()),
                "CSV comma-escaping round-trip preserves hospital name");

        // 21. Swing GUI frames smoke test on EDT
        SwingUtilities.invokeAndWait(() -> {
            LoginFrame lf = new LoginFrame(fmReload, dsReload, rsReload);
            DashboardFrame df = new DashboardFrame(fmReload, dsReload, rsReload, "Arjun", "9876543210");
            DonorRegistrationFrame reg = new DonorRegistrationFrame(df, dsReload, "Arjun", "9876543210");
            SearchDonorFrame search = new SearchDonorFrame(df, dsReload);
            DonorProfileFrame prof = new DonorProfileFrame(df, dsReload, "9876543210");
            BloodRequestFrame req = new BloodRequestFrame(df, rsReload, "9876543210");
            MyRequestsFrame myReq = new MyRequestsFrame(df, rsReload, "9876543210");
            AdminFrame adm = new AdminFrame(fmReload, dsReload, rsReload, admin);

            lf.pack();
            df.pack();
            reg.pack();
            search.pack();
            prof.pack();
            req.pack();
            myReq.pack();
            adm.pack();

            lf.dispose();
            df.dispose();
            reg.dispose();
            search.dispose();
            prof.dispose();
            req.dispose();
            myReq.dispose();
            adm.dispose();
        });
        check(true, "All 8 Swing JFrames instantiate and pack cleanly on EDT");

        System.out.println("ALL TESTS PASSED (" + passed + " checks).");
    }
}
