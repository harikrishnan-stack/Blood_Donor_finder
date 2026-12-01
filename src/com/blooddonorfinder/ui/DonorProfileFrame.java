package com.blooddonorfinder.ui;

import com.blooddonorfinder.exception.DonorNotFoundException;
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
 * Window for viewing, updating, toggling availability, and deleting a donor profile.
 */
public class DonorProfileFrame extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final DonorService donorService;

    private final JTextField lookupField = new JTextField(16);
    private final JButton loadButton = new JButton("Load Profile");

    private final JTextField donorIdField = new JTextField(18);
    private final JTextField fullNameField = new JTextField(18);
    private final JTextField ageField = new JTextField(18);
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JComboBox<String> bloodGroupCombo = new JComboBox<>(DonorService.BLOOD_GROUPS);
    private final JTextField phoneField = new JTextField(18);
    private final JTextField cityField = new JTextField(18);
    private final JComboBox<String> availabilityCombo =
            new JComboBox<>(new String[]{"Available", "Not Available"});

    private final JButton updateButton = new JButton("Update Profile");
    private final JButton toggleAvailButton = new JButton("Toggle Availability");
    private final JButton deleteButton = new JButton("Delete Profile");
    private final JButton closeButton = new JButton("Close");

    private Donor loadedDonor;

    public DonorProfileFrame(JFrame parent, DonorService donorService, String userPhone) {
        this.donorService = donorService;

        setTitle("Donor Profile Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(580, 540);
        setMinimumSize(new Dimension(540, 500));
        setLocationRelativeTo(parent);
        getContentPane().setBackground(LoginFrame.BG_LIGHT);
        setLayout(new BorderLayout(10, 10));

        donorIdField.setEditable(false);
        donorIdField.setBackground(new Color(238, 240, 244));

        add(LoginFrame.createHeaderPanel("Donor Profile Management",
                "Search by Donor ID or Phone Number to view, update, or delete"), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        setFormEditable(false);

        if (userPhone != null && !userPhone.trim().isEmpty()) {
            lookupField.setText(userPhone);
            try {
                populateFields(donorService.findByPhone(userPhone));
            } catch (DonorNotFoundException ignored) {
                // User may not have registered as a donor yet
            }
        }
    }

    private JPanel buildCenterPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(10, 10));
        wrapper.setBackground(LoginFrame.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(10, 20, 4, 20));

        JPanel lookupPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        lookupPanel.setBackground(Color.WHITE);
        lookupPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY),
                new EmptyBorder(4, 10, 4, 10)));

        JLabel lookupLabel = new JLabel("Donor ID or Phone:");
        lookupLabel.setFont(LoginFrame.LABEL_FONT);
        lookupField.setFont(LoginFrame.INPUT_FONT);
        LoginFrame.stylePrimaryButton(loadButton);
        loadButton.addActionListener(this);

        lookupPanel.add(lookupLabel);
        lookupPanel.add(lookupField);
        lookupPanel.add(loadButton);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY),
                new EmptyBorder(12, 18, 12, 18)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Donor ID:", donorIdField);
        addRow(form, gbc, 1, "Full Name:", fullNameField);
        addRow(form, gbc, 2, "Age:", ageField);
        addRow(form, gbc, 3, "Gender:", genderCombo);
        addRow(form, gbc, 4, "Blood Group:", bloodGroupCombo);
        addRow(form, gbc, 5, "Phone Number:", phoneField);
        addRow(form, gbc, 6, "City:", cityField);
        addRow(form, gbc, 7, "Availability:", availabilityCombo);

        wrapper.add(lookupPanel, BorderLayout.NORTH);
        wrapper.add(form, BorderLayout.CENTER);
        return wrapper;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String text, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel label = new JLabel(text);
        label.setFont(LoginFrame.LABEL_FONT);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        comp.setFont(LoginFrame.INPUT_FONT);
        panel.add(comp, gbc);
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(LoginFrame.BG_LIGHT);

        LoginFrame.stylePrimaryButton(updateButton);
        LoginFrame.styleSecondaryButton(toggleAvailButton);
        LoginFrame.styleDangerButton(deleteButton);
        LoginFrame.styleSecondaryButton(closeButton);

        updateButton.addActionListener(this);
        toggleAvailButton.addActionListener(this);
        deleteButton.addActionListener(this);
        closeButton.addActionListener(this);

        panel.add(updateButton);
        panel.add(toggleAvailButton);
        panel.add(deleteButton);
        panel.add(closeButton);
        return panel;
    }

    private void setFormEditable(boolean enabled) {
        fullNameField.setEditable(enabled);
        ageField.setEditable(enabled);
        genderCombo.setEnabled(enabled);
        bloodGroupCombo.setEnabled(enabled);
        phoneField.setEditable(enabled);
        cityField.setEditable(enabled);
        availabilityCombo.setEnabled(enabled);
        updateButton.setEnabled(enabled);
        toggleAvailButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
    }

    private void populateFields(Donor donor) {
        this.loadedDonor = donor;
        donorIdField.setText(donor.getId());
        fullNameField.setText(donor.getName());
        ageField.setText(String.valueOf(donor.getAge()));
        genderCombo.setSelectedItem(donor.getGender());
        bloodGroupCombo.setSelectedItem(donor.getBloodGroup());
        phoneField.setText(donor.getPhoneNumber());
        cityField.setText(donor.getCity());
        availabilityCombo.setSelectedItem(donor.getAvailabilityText());
        setFormEditable(true);
    }

    private void clearFields() {
        this.loadedDonor = null;
        donorIdField.setText("");
        fullNameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        cityField.setText("");
        setFormEditable(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == closeButton) {
            dispose();
        } else if (src == loadButton) {
            loadProfile();
        } else if (src == updateButton) {
            updateProfile();
        } else if (src == toggleAvailButton) {
            toggleAvailability();
        } else if (src == deleteButton) {
            deleteProfile();
        }
    }

    private void loadProfile() {
        try {
            Donor donor = donorService.findByIdOrPhone(lookupField.getText());
            populateFields(donor);
        } catch (DonorNotFoundException ex) {
            clearFields();
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Donor Not Found", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProfile() {
        if (loadedDonor == null) {
            return;
        }
        String name = fullNameField.getText();
        String ageText = ageField.getText();
        String gender = (String) genderCombo.getSelectedItem();
        String bloodGroup = (String) bloodGroupCombo.getSelectedItem();
        String phone = phoneField.getText();
        String city = cityField.getText();
        boolean available = "Available".equals(availabilityCombo.getSelectedItem());

        final int age;
        try {
            age = DonorService.parseAndValidateAge(ageText);
            DonorService.validateDonorFields(name, age, gender, bloodGroup, phone, city);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Donor updated = new Donor(
                loadedDonor.getId(), name.trim(), age, gender,
                bloodGroup, phone.trim(), city.trim(), available);

        updateButton.setEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                donorService.update(updated);
                return null;
            }

            @Override
            protected void done() {
                updateButton.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(DonorProfileFrame.this,
                            "Donor profile updated successfully.",
                            "Profile Updated", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(DonorProfileFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Update Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void toggleAvailability() {
        if (loadedDonor == null) {
            return;
        }
        boolean newStatus = !"Available".equals(availabilityCombo.getSelectedItem());
        toggleAvailButton.setEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                donorService.updateAvailability(loadedDonor.getId(), newStatus);
                return null;
            }

            @Override
            protected void done() {
                toggleAvailButton.setEnabled(true);
                try {
                    get();
                    availabilityCombo.setSelectedItem(newStatus ? "Available" : "Not Available");
                    JOptionPane.showMessageDialog(DonorProfileFrame.this,
                            "Availability changed to: " + (newStatus ? "Available" : "Not Available"),
                            "Availability Updated", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(DonorProfileFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void deleteProfile() {
        if (loadedDonor == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete donor " + loadedDonor.getId()
                        + " (" + loadedDonor.getName() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String idToDelete = loadedDonor.getId();
        deleteButton.setEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                donorService.delete(idToDelete);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    clearFields();
                    lookupField.setText("");
                    JOptionPane.showMessageDialog(DonorProfileFrame.this,
                            "Donor profile " + idToDelete + " deleted.",
                            "Profile Deleted", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    deleteButton.setEnabled(true);
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(DonorProfileFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Delete Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
