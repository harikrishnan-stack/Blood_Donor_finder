package com.blooddonorfinder.ui;

import com.blooddonorfinder.exception.InvalidInputException;
import com.blooddonorfinder.model.BloodRequest;
import com.blooddonorfinder.service.DonorService;
import com.blooddonorfinder.service.RequestService;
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
 * Form window for submitting a new blood request.
 */
public class BloodRequestFrame extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final RequestService requestService;
    private final String userPhone;

    private final JTextField requestIdField = new JTextField(18);
    private final JTextField patientNameField = new JTextField(18);
    private final JComboBox<String> bloodGroupCombo = new JComboBox<>(DonorService.BLOOD_GROUPS);
    private final JTextField hospitalField = new JTextField(18);
    private final JTextField cityField = new JTextField(18);
    private final JTextField contactField = new JTextField(18);
    private final JTextField unitsField = new JTextField("1", 18);

    private final JButton submitButton = new JButton("Submit Request");
    private final JButton clearButton = new JButton("Clear");
    private final JButton closeButton = new JButton("Close");

    public BloodRequestFrame(JFrame parent, RequestService requestService, String userPhone) {
        this.requestService = requestService;
        this.userPhone = userPhone;

        setTitle("Submit Blood Request");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(530, 470);
        setMinimumSize(new Dimension(490, 440));
        setLocationRelativeTo(parent);
        getContentPane().setBackground(LoginFrame.BG_LIGHT);
        setLayout(new BorderLayout(10, 10));

        requestIdField.setText(requestService.generateNextRequestId());
        requestIdField.setEditable(false);
        requestIdField.setBackground(new Color(238, 240, 244));
        if (userPhone != null) {
            contactField.setText(userPhone);
        }

        add(LoginFrame.createHeaderPanel("Submit Blood Request",
                "Provide patient and hospital details to log a blood request"), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.CENTER);
        add(buildFooterPanel(), BorderLayout.SOUTH);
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

        addRow(form, gbc, 0, "Request ID (Auto):", requestIdField);
        addRow(form, gbc, 1, "Patient Name:", patientNameField);
        addRow(form, gbc, 2, "Required Blood Group:", bloodGroupCombo);
        addRow(form, gbc, 3, "Hospital Name:", hospitalField);
        addRow(form, gbc, 4, "City:", cityField);
        addRow(form, gbc, 5, "Contact Number:", contactField);
        addRow(form, gbc, 6, "Required Units (1 - 20):", unitsField);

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

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout(4, 4));
        footer.setBackground(LoginFrame.BG_LIGHT);
        footer.setBorder(new EmptyBorder(0, 16, 10, 16));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        btnPanel.setBackground(LoginFrame.BG_LIGHT);
        LoginFrame.stylePrimaryButton(submitButton);
        LoginFrame.styleSecondaryButton(clearButton);
        LoginFrame.styleSecondaryButton(closeButton);

        submitButton.addActionListener(this);
        clearButton.addActionListener(this);
        closeButton.addActionListener(this);

        btnPanel.add(submitButton);
        btnPanel.add(clearButton);
        btnPanel.add(closeButton);

        footer.add(btnPanel, BorderLayout.NORTH);
        footer.add(LoginFrame.createDisclaimerLabel(), BorderLayout.SOUTH);
        return footer;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == closeButton) {
            dispose();
        } else if (e.getSource() == clearButton) {
            patientNameField.setText("");
            bloodGroupCombo.setSelectedIndex(0);
            hospitalField.setText("");
            cityField.setText("");
            unitsField.setText("1");
        } else if (e.getSource() == submitButton) {
            submitRequest();
        }
    }

    private void submitRequest() {
        String patientName = patientNameField.getText();
        String bloodGroup = (String) bloodGroupCombo.getSelectedItem();
        String hospital = hospitalField.getText();
        String city = cityField.getText();
        String contact = contactField.getText();
        String unitsText = unitsField.getText();

        try {
            int units = RequestService.parseAndValidateUnits(unitsText);
            RequestService.validateRequestFields(patientName, bloodGroup, hospital, city, contact, units);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        submitButton.setEnabled(false);
        SwingWorker<BloodRequest, Void> worker = new SwingWorker<>() {
            @Override
            protected BloodRequest doInBackground() throws Exception {
                return requestService.createRequest(
                        patientName, bloodGroup, hospital, city, contact, unitsText, userPhone);
            }

            @Override
            protected void done() {
                submitButton.setEnabled(true);
                try {
                    BloodRequest created = get();
                    JOptionPane.showMessageDialog(BloodRequestFrame.this,
                            "Blood request submitted successfully!\n"
                                    + "Request ID: " + created.getRequestId() + "\n"
                                    + "Patient: " + created.getPatientName() + "\n"
                                    + "Blood Group: " + created.getRequiredBloodGroup() + "\n"
                                    + "Units: " + created.getUnitsRequired() + "\n"
                                    + "Status: " + created.getStatus(),
                            "Request Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    requestIdField.setText(requestService.generateNextRequestId());
                    patientNameField.setText("");
                    hospitalField.setText("");
                    cityField.setText("");
                    unitsField.setText("1");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(BloodRequestFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Request Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
