package com.blooddonorfinder.ui;

import com.blooddonorfinder.exception.InvalidInputException;
import com.blooddonorfinder.model.Admin;
import com.blooddonorfinder.service.DonorService;
import com.blooddonorfinder.service.RequestService;
import com.blooddonorfinder.util.FileManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Initial login window allowing Customer/User or Admin sign-in.
 */
public class LoginFrame extends JFrame implements ActionListener, ItemListener {

    private static final long serialVersionUID = 1L;

    public static final Color PRIMARY_RED = new Color(178, 34, 34);
    public static final Color SECONDARY_SLATE = new Color(70, 90, 110);
    public static final Color DANGER_RED = new Color(153, 27, 27);
    public static final Color BG_LIGHT = new Color(248, 249, 251);
    public static final Color BORDER_GRAY = new Color(215, 220, 228);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font INPUT_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 13);

    private static final String ADMIN_PASSWORD = "admin123";

    private final FileManager fileManager;
    private final DonorService donorService;
    private final RequestService requestService;

    private final JRadioButton userRadio = new JRadioButton("Customer / User", true);
    private final JRadioButton adminRadio = new JRadioButton("Admin", false);
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cardLayout);

    private final JTextField userNameField = new JTextField(18);
    private final JTextField userPhoneField = new JTextField(18);
    private final JPasswordField adminPasswordField = new JPasswordField(18);
    private final JButton loginButton = new JButton("Login");
    private final JButton exitButton = new JButton("Exit");

    public LoginFrame(FileManager fileManager, DonorService donorService, RequestService requestService) {
        this.fileManager = fileManager;
        this.donorService = donorService;
        this.requestService = requestService;

        setTitle("Blood Donor Finder - Login");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(520, 400);
        setMinimumSize(new Dimension(480, 380));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_LIGHT);
        setLayout(new BorderLayout(10, 10));

        add(createHeaderPanel("Blood Donor Finder", "Academic Blood Donor Directory & Request Portal"),
                BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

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

    private JPanel buildCenterPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(12, 12));
        wrapper.setBackground(BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(12, 24, 8, 24));

        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 6));
        rolePanel.setBackground(Color.WHITE);
        rolePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(6, 12, 6, 12)));

        ButtonGroup group = new ButtonGroup();
        group.add(userRadio);
        group.add(adminRadio);
        userRadio.setBackground(Color.WHITE);
        adminRadio.setBackground(Color.WHITE);
        userRadio.setFont(LABEL_FONT);
        adminRadio.setFont(LABEL_FONT);
        userRadio.addItemListener(this);
        adminRadio.addItemListener(this);

        JLabel roleLabel = new JLabel("Login As:");
        roleLabel.setFont(LABEL_FONT);
        rolePanel.add(roleLabel);
        rolePanel.add(userRadio);
        rolePanel.add(adminRadio);

        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(16, 20, 16, 20)));
        cardsPanel.add(buildUserPanel(), "USER");
        cardsPanel.add(buildAdminPanel(), "ADMIN");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        btnPanel.setBackground(BG_LIGHT);
        stylePrimaryButton(loginButton);
        styleSecondaryButton(exitButton);
        loginButton.addActionListener(this);
        exitButton.addActionListener(this);
        getRootPane().setDefaultButton(loginButton);
        btnPanel.add(loginButton);
        btnPanel.add(exitButton);

        wrapper.add(rolePanel, BorderLayout.NORTH);
        wrapper.add(cardsPanel, BorderLayout.CENTER);
        wrapper.add(btnPanel, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel buildUserPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        userNameField.setFont(INPUT_FONT);
        userPhoneField.setFont(INPUT_FONT);

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(LABEL_FONT);
        panel.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(userNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel phoneLabel = new JLabel("Phone Number (10 digits):");
        phoneLabel.setFont(LABEL_FONT);
        panel.add(phoneLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(userPhoneField, gbc);

        return panel;
    }

    private JPanel buildAdminPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        adminPasswordField.setFont(INPUT_FONT);

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel passLabel = new JLabel("Admin Password:");
        passLabel.setFont(LABEL_FONT);
        panel.add(passLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(adminPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        JLabel hintLabel = new JLabel("Enter administrator password to manage donors and requests.");
        hintLabel.setFont(SUBTITLE_FONT);
        hintLabel.setForeground(Color.DARK_GRAY);
        panel.add(hintLabel, gbc);

        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG_LIGHT);
        footer.setBorder(new EmptyBorder(0, 16, 10, 16));
        footer.add(createDisclaimerLabel(), BorderLayout.CENTER);
        return footer;
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getStateChange() == ItemEvent.SELECTED) {
            if (userRadio.isSelected()) {
                cardLayout.show(cardsPanel, "USER");
            } else {
                cardLayout.show(cardsPanel, "ADMIN");
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == exitButton) {
            donorService.saveToFile();
            requestService.saveToFile();
            dispose();
            System.exit(0);
            return;
        }

        if (e.getSource() == loginButton) {
            if (userRadio.isSelected()) {
                handleUserLogin();
            } else {
                handleAdminLogin();
            }
        }
    }

    private void handleUserLogin() {
        String name = userNameField.getText().trim();
        String phone = userPhoneField.getText().trim();
        try {
            DonorService.validateName(name, "Name");
            DonorService.validatePhone(phone, "Phone number");
            try {
                fileManager.recordUserLogin(name, phone, LocalDate.now().toString());
            } catch (IOException ignored) {
                // Login proceeds even if user history log fails
            }
            DashboardFrame dashboard = new DashboardFrame(
                    fileManager, donorService, requestService, name, phone);
            dashboard.setVisible(true);
            dispose();
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAdminLogin() {
        String entered = new String(adminPasswordField.getPassword());
        if (!ADMIN_PASSWORD.equals(entered)) {
            JOptionPane.showMessageDialog(this,
                    "Invalid admin password. Please try again.",
                    "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            adminPasswordField.setText("");
            adminPasswordField.requestFocusInWindow();
            return;
        }
        Admin admin = new Admin("ADM-01", "System Administrator", "0000000000", "admin");
        AdminFrame adminFrame = new AdminFrame(fileManager, donorService, requestService, admin);
        adminFrame.setVisible(true);
        dispose();
    }

    public static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.setBackground(PRIMARY_RED);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(SUBTITLE_FONT);
        subLabel.setForeground(new Color(250, 230, 230));

        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subLabel, BorderLayout.SOUTH);
        return header;
    }

    public static JLabel createDisclaimerLabel() {
        JLabel note = new JLabel(
                "Academic donor directory only - not a medical matching or transfusion approval system.",
                SwingConstants.CENTER);
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setForeground(new Color(105, 112, 122));
        return note;
    }

    public static void stylePrimaryButton(JButton button) {
        styleButton(button, PRIMARY_RED, Color.WHITE);
    }

    public static void styleSecondaryButton(JButton button) {
        styleButton(button, SECONDARY_SLATE, Color.WHITE);
    }

    public static void styleDangerButton(JButton button) {
        styleButton(button, DANGER_RED, Color.WHITE);
    }

    private static void styleButton(JButton button, Color bg, Color fg) {
        button.setFont(BUTTON_FONT);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleTable(JTable table) {
        table.setFont(INPUT_FONT);
        table.setRowHeight(26);
        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setBackground(new Color(235, 238, 243));
        table.getTableHeader().setForeground(Color.DARK_GRAY);
        table.setGridColor(BORDER_GRAY);
        table.setSelectionBackground(new Color(252, 226, 226));
        table.setSelectionForeground(Color.BLACK);
    }
}
