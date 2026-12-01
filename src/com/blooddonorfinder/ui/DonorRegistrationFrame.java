package com.blooddonorfinder.ui;

import com.blooddonorfinder.exception.InvalidInputException;
import com.blooddonorfinder.model.Donor;
import com.blooddonorfinder.service.DonorService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/**
 * Form window for registering a new blood donor using background SwingWorker persistence.
 */
public class DonorRegistrationFrame extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final DonorService donorService;

    private final JTextField donorIdField = new JTextField(18);
    private final JTextField fullNameField = new JTextField(18);
    private final JTextField ageField = new JTextField(18);
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JComboBox<String> bloodGroupCombo = new JComboBox<>(DonorService.BLOOD_GROUPS);
    private final JTextField phoneField = new JTextField(18);
    private final JTextField cityField = new JTextField(18);
    private final JComboBox<String> availabilityCombo =
            new JComboBox<>(new String[]{"Available", "Not Available"});

    private final JButton registerButton = new JButton("Register Donor");
    private final JButton clearButton = new JButton("Clear");
    private final JButton closeButton = new JButton("Close");

    public DonorRegistrationFrame(JFrame parent, DonorService donorService,
                                  String defaultName, String defaultPhone) {
        this.donorService = donorService;

        setTitle("Register as Blood Donor");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 490);
        setMinimumSize(new Dimension(480, 460));
        setLocationRelativeTo(parent);
        getContentPane().setBackground(LoginFrame.BG_LIGHT);
        setLayout(new BorderLayout(10, 10));

        donorIdField.setText(donorService.generateNextDonorId());
        donorIdField.setEditable(false);
        donorIdField.setBackground(new Color(238, 240, 244));
        if (defaultName != null) {
            fullNameField.setText(defaultName);
        }
        if (defaultPhone != null) {
            phoneField.setText(defaultPhone);
        }

        add(LoginFrame.createHeaderPanel("Donor Registration",
                "Enter donor details to join the Blood Donor Finder directory"), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(LoginFrame.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(10, 20, 4, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY),
                new EmptyBorder(14, 18, 14, 18)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Donor ID (Auto):", donorIdField);
        addRow(form, gbc, 1, "Full Name:", fullNameField);
        addRow(form, gbc, 2, "Age (18 - 65):", ageField);
        addRow(form, gbc, 3, "Gender:", genderCombo);
        addRow(form, gbc, 4, "Blood Group:", bloodGroupCombo);
        addRow(form, gbc, 5, "Phone Number:", phoneField);
        addRow(form, gbc, 6, "City:", cityField);
        addRow(form, gbc, 7, "Availability:", availabilityCombo);

        wrapper.add(form, BorderLayout.CENTER);
        return wrapper;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText,
                        java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(LoginFrame.LABEL_FONT);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        comp.setFont(LoginFrame.INPUT_FONT);
        panel.add(comp, gbc);
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        panel.setBackground(LoginFrame.BG_LIGHT);

        LoginFrame.stylePrimaryButton(registerButton);
        LoginFrame.styleSecondaryButton(clearButton);
        LoginFrame.styleSecondaryButton(closeButton);

        registerButton.addActionListener(this);
        clearButton.addActionListener(this);
        closeButton.addActionListener(this);

        panel.add(registerButton);
        panel.add(clearButton);
        panel.add(closeButton);
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == closeButton) {
            dispose();
        } else if (e.getSource() == clearButton) {
            fullNameField.setText("");
            ageField.setText("");
            genderCombo.setSelectedIndex(0);
            bloodGroupCombo.setSelectedIndex(0);
            phoneField.setText("");
            cityField.setText("");
            availabilityCombo.setSelectedIndex(0);
        } else if (e.getSource() == registerButton) {
            submitRegistration();
        }
    }

    private void submitRegistration() {
        String name = fullNameField.getText();
        String ageText = ageField.getText();
        String gender = (String) genderCombo.getSelectedItem();
        String bloodGroup = (String) bloodGroupCombo.getSelectedItem();
        String phone = phoneField.getText();
        String city = cityField.getText();
        boolean available = "Available".equals(availabilityCombo.getSelectedItem());

        try {
            int age = DonorService.parseAndValidateAge(ageText);
            DonorService.validateDonorFields(name, age, gender, bloodGroup, phone, city);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        registerButton.setEnabled(false);
        SwingWorker<Donor, Void> worker = new SwingWorker<>() {
            @Override
            protected Donor doInBackground() throws Exception {
                return donorService.registerDonor(name, ageText, gender, bloodGroup, phone, city, available);
            }

            @Override
            protected void done() {
                registerButton.setEnabled(true);
                try {
                    Donor created = get();
                    JOptionPane.showMessageDialog(DonorRegistrationFrame.this,
                            "Donor registered successfully!\nDonor ID: " + created.getId()
                                    + "\nName: " + created.getName()
                                    + "\nBlood Group: " + created.getBloodGroup(),
                            "Registration Complete", JOptionPane.INFORMATION_MESSAGE);
                    donorIdField.setText(donorService.generateNextDonorId());
                    ageField.setText("");
                    cityField.setText("");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = cause != null ? cause.getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(DonorRegistrationFrame.this, msg,
                            "Registration Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
