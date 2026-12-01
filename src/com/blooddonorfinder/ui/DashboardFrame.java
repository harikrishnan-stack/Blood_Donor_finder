package com.blooddonorfinder.ui;

import com.blooddonorfinder.service.DonorService;
import com.blooddonorfinder.service.RequestService;
import com.blooddonorfinder.util.FileManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Main navigation dashboard for Customer/User actions.
 */
public class DashboardFrame extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final FileManager fileManager;
    private final DonorService donorService;
    private final RequestService requestService;
    private final String userName;
    private final String userPhone;

    private final JButton registerDonorBtn = new JButton("Register as Blood Donor");
    private final JButton findDonorBtn = new JButton("Find Blood Donors");
    private final JButton profileBtn = new JButton("Donor Profile Management");
    private final JButton requestBloodBtn = new JButton("Submit Blood Request");
    private final JButton myRequestsBtn = new JButton("My Requests");
    private final JButton logoutBtn = new JButton("Logout");

    public DashboardFrame(FileManager fileManager, DonorService donorService,
                          RequestService requestService, String userName, String userPhone) {
        this.fileManager = fileManager;
        this.donorService = donorService;
        this.requestService = requestService;
        this.userName = userName;
        this.userPhone = userPhone;

        setTitle("Blood Donor Finder - User Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(580, 440);
        setMinimumSize(new Dimension(540, 400));
        setLocationRelativeTo(null);
        getContentPane().setBackground(LoginFrame.BG_LIGHT);
        setLayout(new BorderLayout(10, 10));

        add(LoginFrame.createHeaderPanel(
                "Welcome, " + userName,
                "Signed in as Customer / User | Phone: " + userPhone),
                BorderLayout.NORTH);
        add(buildMenuPanel(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                donorService.saveToFile();
                requestService.saveToFile();
                dispose();
                System.exit(0);
            }
        });
    }

    private JPanel buildMenuPanel() {
        JPanel outer = new JPanel(new BorderLayout(10, 10));
        outer.setBackground(LoginFrame.BG_LIGHT);
        outer.setBorder(new EmptyBorder(14, 24, 8, 24));

        JLabel prompt = new JLabel("Choose an option below:", SwingConstants.LEFT);
        prompt.setFont(LoginFrame.LABEL_FONT);
        outer.add(prompt, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 2, 14, 14));
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY),
                new EmptyBorder(18, 18, 18, 18)));

        LoginFrame.stylePrimaryButton(registerDonorBtn);
        LoginFrame.stylePrimaryButton(findDonorBtn);
        LoginFrame.styleSecondaryButton(profileBtn);
        LoginFrame.stylePrimaryButton(requestBloodBtn);
        LoginFrame.styleSecondaryButton(myRequestsBtn);
        LoginFrame.styleDangerButton(logoutBtn);

        JButton[] buttons = {
                registerDonorBtn, findDonorBtn, profileBtn,
                requestBloodBtn, myRequestsBtn, logoutBtn
        };
        for (JButton btn : buttons) {
            btn.addActionListener(this);
            grid.add(btn);
        }

        outer.add(grid, BorderLayout.CENTER);
        return outer;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(LoginFrame.BG_LIGHT);
        footer.setBorder(new EmptyBorder(0, 16, 10, 16));
        footer.add(LoginFrame.createDisclaimerLabel(), BorderLayout.CENTER);
        return footer;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == registerDonorBtn) {
            new DonorRegistrationFrame(this, donorService, userName, userPhone).setVisible(true);
        } else if (src == findDonorBtn) {
            new SearchDonorFrame(this, donorService).setVisible(true);
        } else if (src == profileBtn) {
            new DonorProfileFrame(this, donorService, userPhone).setVisible(true);
        } else if (src == requestBloodBtn) {
            new BloodRequestFrame(this, requestService, userPhone).setVisible(true);
        } else if (src == myRequestsBtn) {
            new MyRequestsFrame(this, requestService, userPhone).setVisible(true);
        } else if (src == logoutBtn) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Save data and return to Login screen?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                donorService.saveToFile();
                requestService.saveToFile();
                new LoginFrame(fileManager, donorService, requestService).setVisible(true);
                dispose();
            }
        }
    }
}
