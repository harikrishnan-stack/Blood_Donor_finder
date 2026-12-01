import com.blooddonorfinder.model.Admin;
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
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Renders real Swing application frames and dialogs into PNG screenshots under docs/screenshots/.
 */
public class CaptureScreens {

    private static final File OUT_DIR = new File("docs/screenshots");

    public static void main(String[] args) throws Exception {
        if (!OUT_DIR.exists()) {
            OUT_DIR.mkdirs();
        }

        FileManager fileManager = new FileManager();
        DonorService donorService = new DonorService(fileManager);
        RequestService requestService = new RequestService(fileManager);
        Admin admin = new Admin("ADM-01", "System Administrator", "0000000000", "admin");

        SwingUtilities.invokeAndWait(() -> {
            try {
                // 1. Login Screen (Customer/User)
                LoginFrame loginUser = new LoginFrame(fileManager, donorService, requestService);
                setTextFieldByIndex(loginUser, 0, "Ramesh Krishnan");
                setTextFieldByIndex(loginUser, 1, "9876500112");
                renderWindow(loginUser, "01_login_screen.png");
                loginUser.dispose();

                // 2. User Dashboard
                DashboardFrame dashboard = new DashboardFrame(
                        fileManager, donorService, requestService, "Ramesh Krishnan", "9876500112");
                renderWindow(dashboard, "02_user_dashboard.png");

                // 3. Donor Registration
                DonorRegistrationFrame regFrame = new DonorRegistrationFrame(
                        dashboard, donorService, "Ramesh Krishnan", "9876500112");
                setTextFieldByIndex(regFrame, 2, "25");
                setTextFieldByIndex(regFrame, 4, "Chennai");
                renderWindow(regFrame, "03_donor_registration.png");
                regFrame.dispose();

                // 4. Donor Search (All Available)
                SearchDonorFrame searchAll = new SearchDonorFrame(dashboard, donorService);
                renderWindow(searchAll, "04_donor_search.png");

                // 5. Search Results (Filtered O+ in Chennai)
                setComboByValue(searchAll, "O+");
                setTextFieldByIndex(searchAll, 0, "Chennai");
                searchAll.performSearch(false);
                renderWindow(searchAll, "05_search_results.png");
                searchAll.dispose();

                // 6. Blood Request Form
                BloodRequestFrame reqFrame = new BloodRequestFrame(
                        dashboard, requestService, "9876500112");
                setTextFieldByIndex(reqFrame, 1, "Karthik Subramanian");
                setTextFieldByIndex(reqFrame, 2, "Apollo Hospital");
                setTextFieldByIndex(reqFrame, 3, "Chennai");
                setTextFieldByIndex(reqFrame, 5, "2");
                renderWindow(reqFrame, "06_blood_request_form.png");

                // 7. Request Confirmation Dialog
                JOptionPane confirmPane = new JOptionPane(
                        "Blood request submitted successfully!\n"
                                + "Request ID: REQ-1004\n"
                                + "Patient: Karthik Subramanian\n"
                                + "Blood Group: O+\n"
                                + "Units: 2\n"
                                + "Status: Pending",
                        JOptionPane.INFORMATION_MESSAGE);
                JDialog confirmDialog = confirmPane.createDialog(reqFrame, "Request Confirmation");
                renderWindow(confirmDialog, "07_request_confirmation.png");
                confirmDialog.dispose();
                reqFrame.dispose();

                // 8. My Requests
                MyRequestsFrame myRequests = new MyRequestsFrame(
                        dashboard, requestService, "9876500112");
                selectFirstRow(myRequests);
                renderWindow(myRequests, "08_my_requests.png");
                myRequests.dispose();

                // Donor Profile Management (extra screen)
                DonorProfileFrame profileFrame = new DonorProfileFrame(
                        dashboard, donorService, "9876543210");
                renderWindow(profileFrame, "14_donor_profile.png");
                profileFrame.dispose();

                // 9. Admin Login
                LoginFrame loginAdmin = new LoginFrame(fileManager, donorService, requestService);
                selectRadio(loginAdmin, "Admin");
                setPasswordField(loginAdmin, "admin123");
                renderWindow(loginAdmin, "09_admin_login.png");
                loginAdmin.dispose();

                // 10. Admin Panel (Overview)
                AdminFrame adminFrame = new AdminFrame(
                        fileManager, donorService, requestService, admin);
                renderWindow(adminFrame, "10_admin_panel.png");

                // 11. Admin Donor Management (with row selected in editor)
                selectFirstRow(adminFrame);
                renderWindow(adminFrame, "11_admin_donor_management.png");

                // 12. Admin Request Management (tab 2)
                adminFrame.getTabbedPane().setSelectedIndex(1);
                selectFirstRow(adminFrame);
                renderWindow(adminFrame, "12_admin_request_management.png");
                adminFrame.dispose();

                // 13. Error Dialog (Invalid phone number)
                JOptionPane errorPane = new JOptionPane(
                        "Phone number must be a valid 10-digit number.",
                        JOptionPane.ERROR_MESSAGE);
                JDialog errorDialog = errorPane.createDialog(dashboard, "Validation Error");
                renderWindow(errorDialog, "13_error_dialog.png");
                errorDialog.dispose();

                dashboard.dispose();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        System.out.println("Screenshots saved to " + OUT_DIR.getAbsolutePath());
    }

    private static void renderWindow(java.awt.Window window, String filename) throws Exception {
        if (window instanceof JDialog) {
            window.pack();
        }
        window.addNotify();
        window.validate();
        layoutRecursive(window);

        javax.swing.JRootPane rootPane = ((javax.swing.RootPaneContainer) window).getRootPane();
        int w = rootPane.getWidth() > 0 ? rootPane.getWidth() : window.getWidth();
        int h = rootPane.getHeight() > 0 ? rootPane.getHeight() : window.getHeight();
        rootPane.setSize(w, h);
        layoutRecursive(rootPane);

        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(java.awt.Color.WHITE);
        g2d.fillRect(0, 0, w, h);
        rootPane.printAll(g2d);
        g2d.dispose();
        ImageIO.write(img, "png", new File(OUT_DIR, filename));
    }

    private static void layoutRecursive(Container container) {
        container.doLayout();
        for (Component c : container.getComponents()) {
            if (c instanceof Container) {
                layoutRecursive((Container) c);
            }
        }
    }

    private static void setTextFieldByIndex(Container root, int targetIndex, String value) {
        int[] count = {0};
        visitComponents(root, c -> {
            if (c instanceof JTextField && !(c instanceof JPasswordField)) {
                if (count[0] == targetIndex) {
                    ((JTextField) c).setText(value);
                }
                count[0]++;
            }
        });
    }

    private static void setPasswordField(Container root, String value) {
        visitComponents(root, c -> {
            if (c instanceof JPasswordField) {
                ((JPasswordField) c).setText(value);
            }
        });
    }

    private static void setComboByValue(Container root, String value) {
        visitComponents(root, c -> {
            if (c instanceof JComboBox) {
                ((JComboBox<?>) c).setSelectedItem(value);
            }
        });
    }

    private static void selectRadio(Container root, String text) {
        visitComponents(root, c -> {
            if (c instanceof JRadioButton && text.equals(((JRadioButton) c).getText())) {
                ((JRadioButton) c).doClick();
            }
        });
    }

    private static void selectFirstRow(Container root) {
        visitComponents(root, c -> {
            if (c instanceof JTable) {
                JTable table = (JTable) c;
                if (table.getRowCount() > 0) {
                    table.setRowSelectionInterval(0, 0);
                }
            }
        });
    }

    private static void visitComponents(Container root, java.util.function.Consumer<Component> visitor) {
        for (Component c : root.getComponents()) {
            visitor.accept(c);
            if (c instanceof Container) {
                visitComponents((Container) c, visitor);
            }
        }
    }
}
