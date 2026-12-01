package com.blooddonorfinder.ui;

import com.blooddonorfinder.exception.InvalidInputException;
import com.blooddonorfinder.model.Admin;
import com.blooddonorfinder.model.BloodRequest;
import com.blooddonorfinder.model.DonationRequest;
import com.blooddonorfinder.model.Donor;
import com.blooddonorfinder.service.DonorService;
import com.blooddonorfinder.service.RequestService;
import com.blooddonorfinder.util.FileManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Administrative console for managing all registered donors and blood requests.
 */
public class AdminFrame extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final FileManager fileManager;
    private final DonorService donorService;
    private final RequestService requestService;
    private final Admin admin;

    private final JTabbedPane tabbedPane = new JTabbedPane();
    private final JButton logoutButton = new JButton("Logout");

    // Donor Management components
    private final JComboBox<String> searchBgCombo;
    private final JTextField searchCityField = new JTextField(14);
    private final JButton searchDonorBtn = new JButton("Search");
    private final JButton showAllDonorsBtn = new JButton("Show All");

    private final DefaultTableModel donorTableModel;
    private final JTable donorTable;

    private final JTextField donorIdField = new JTextField(12);
    private final JTextField donorNameField = new JTextField(14);
    private final JTextField donorAgeField = new JTextField(6);
    private final JComboBox<String> donorGenderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JComboBox<String> donorBgCombo = new JComboBox<>(DonorService.BLOOD_GROUPS);
    private final JTextField donorPhoneField = new JTextField(12);
    private final JTextField donorCityField = new JTextField(12);
    private final JComboBox<String> donorAvailCombo =
            new JComboBox<>(new String[]{"Available", "Not Available"});

    private final JButton addDonorBtn = new JButton("Add Donor");
    private final JButton updateDonorBtn = new JButton("Update Donor");
    private final JButton removeDonorBtn = new JButton("Remove Donor");
    private final JButton clearDonorBtn = new JButton("Clear");

    // Request Management components
    private final DefaultTableModel requestTableModel;
    private final JTable requestTable;
    private final JTextField selectedReqIdField = new JTextField(12);
    private final JComboBox<String> statusCombo = new JComboBox<>(RequestService.REQUEST_STATUSES);
    private final JButton updateStatusBtn = new JButton("Update Status");
    private final JButton refreshRequestsBtn = new JButton("Refresh");

    public AdminFrame(FileManager fileManager, DonorService donorService,
                      RequestService requestService, Admin admin) {
        this.fileManager = fileManager;
        this.donorService = donorService;
        this.requestService = requestService;
        this.admin = admin;

        String[] searchBgOptions = new String[DonorService.BLOOD_GROUPS.length + 1];
        searchBgOptions[0] = "All";
        System.arraycopy(DonorService.BLOOD_GROUPS, 0, searchBgOptions, 1, DonorService.BLOOD_GROUPS.length);
        this.searchBgCombo = new JComboBox<>(searchBgOptions);

        String[] donorCols = {"Donor ID", "Full Name", "Age", "Gender", "Blood Group", "Phone", "City", "Availability"};
        this.donorTableModel = new DefaultTableModel(donorCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.donorTable = new JTable(donorTableModel);
        donorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        LoginFrame.styleTable(donorTable);

        String[] reqCols = {"Request ID", "Patient", "Blood Group", "Hospital", "City", "Contact", "Units", "Status", "Date"};
        this.requestTableModel = new DefaultTableModel(reqCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.requestTable = new JTable(requestTableModel);
        requestTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        LoginFrame.styleTable(requestTable);

        setTitle("Blood Donor Finder - Admin Panel");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1020, 640);
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(LoginFrame.BG_LIGHT);
        setLayout(new BorderLayout(8, 8));

        add(LoginFrame.createHeaderPanel("Admin Panel",
                "Logged in as " + admin.getName() + " (" + admin.getRole() + ")"),
                BorderLayout.NORTH);

        tabbedPane.setFont(LoginFrame.LABEL_FONT);
        tabbedPane.addTab("Manage Donors", buildDonorTab());
        tabbedPane.addTab("Manage Blood Requests", buildRequestTab());
        add(tabbedPane, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        setupTableListeners();
        refreshDonorTable(donorService.getAll());
        refreshRequestTable();
        clearDonorForm();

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

    public JTabbedPane getTabbedPane() {
        return tabbedPane;
    }

    private JPanel buildDonorTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(LoginFrame.BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY),
                new EmptyBorder(4, 10, 4, 10)));

        JLabel bgLbl = new JLabel("Blood Group:");
        bgLbl.setFont(LoginFrame.LABEL_FONT);
        searchBgCombo.setFont(LoginFrame.INPUT_FONT);

        JLabel cityLbl = new JLabel("City:");
        cityLbl.setFont(LoginFrame.LABEL_FONT);
        searchCityField.setFont(LoginFrame.INPUT_FONT);

        LoginFrame.stylePrimaryButton(searchDonorBtn);
        LoginFrame.styleSecondaryButton(showAllDonorsBtn);
        searchDonorBtn.addActionListener(this);
        showAllDonorsBtn.addActionListener(this);

        searchBar.add(bgLbl);
        searchBar.add(searchBgCombo);
        searchBar.add(cityLbl);
        searchBar.add(searchCityField);
        searchBar.add(searchDonorBtn);
        searchBar.add(showAllDonorsBtn);

        JScrollPane tableScroll = new JScrollPane(donorTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY));

        JPanel editorCard = new JPanel(new BorderLayout(8, 8));
        editorCard.setBackground(Color.WHITE);
        editorCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        donorIdField.setEditable(false);
        donorIdField.setBackground(new Color(238, 240, 244));

        addGridPair(fields, gbc, 0, 0, "Donor ID:", donorIdField);
        addGridPair(fields, gbc, 0, 2, "Full Name:", donorNameField);
        addGridPair(fields, gbc, 0, 4, "Age:", donorAgeField);
        addGridPair(fields, gbc, 0, 6, "Gender:", donorGenderCombo);
        addGridPair(fields, gbc, 1, 0, "Blood Group:", donorBgCombo);
        addGridPair(fields, gbc, 1, 2, "Phone:", donorPhoneField);
        addGridPair(fields, gbc, 1, 4, "City:", donorCityField);
        addGridPair(fields, gbc, 1, 6, "Availability:", donorAvailCombo);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        actionRow.setBackground(Color.WHITE);
        LoginFrame.stylePrimaryButton(addDonorBtn);
        LoginFrame.styleSecondaryButton(updateDonorBtn);
        LoginFrame.styleDangerButton(removeDonorBtn);
        LoginFrame.styleSecondaryButton(clearDonorBtn);

        addDonorBtn.addActionListener(this);
        updateDonorBtn.addActionListener(this);
        removeDonorBtn.addActionListener(this);
        clearDonorBtn.addActionListener(this);

        actionRow.add(addDonorBtn);
        actionRow.add(updateDonorBtn);
        actionRow.add(removeDonorBtn);
        actionRow.add(clearDonorBtn);

        editorCard.add(fields, BorderLayout.CENTER);
        editorCard.add(actionRow, BorderLayout.SOUTH);

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(editorCard, BorderLayout.SOUTH);
        return panel;
    }

    private void addGridPair(JPanel panel, GridBagConstraints gbc, int row, int col,
                             String labelText, java.awt.Component comp) {
        gbc.gridy = row;
        gbc.gridx = col;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(LoginFrame.LABEL_FONT);
        panel.add(label, gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 1.0;
        comp.setFont(LoginFrame.INPUT_FONT);
        panel.add(comp, gbc);
    }

    private JPanel buildRequestTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(LoginFrame.BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 14, 10, 14));

        JScrollPane scrollPane = new JScrollPane(requestTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY));

        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        controlBar.setBackground(Color.WHITE);
        controlBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY),
                new EmptyBorder(6, 10, 6, 10)));

        selectedReqIdField.setEditable(false);
        selectedReqIdField.setFont(LoginFrame.INPUT_FONT);
        selectedReqIdField.setBackground(new Color(238, 240, 244));
        statusCombo.setFont(LoginFrame.INPUT_FONT);

        LoginFrame.stylePrimaryButton(updateStatusBtn);
        LoginFrame.styleSecondaryButton(refreshRequestsBtn);
        updateStatusBtn.addActionListener(this);
        refreshRequestsBtn.addActionListener(this);

        JLabel idLbl = new JLabel("Selected Request ID:");
        idLbl.setFont(LoginFrame.LABEL_FONT);
        JLabel stLbl = new JLabel("New Status:");
        stLbl.setFont(LoginFrame.LABEL_FONT);

        controlBar.add(idLbl);
        controlBar.add(selectedReqIdField);
        controlBar.add(stLbl);
        controlBar.add(statusCombo);
        controlBar.add(updateStatusBtn);
        controlBar.add(refreshRequestsBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(controlBar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(LoginFrame.BG_LIGHT);
        footer.setBorder(new EmptyBorder(0, 16, 10, 16));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setBackground(LoginFrame.BG_LIGHT);
        LoginFrame.styleDangerButton(logoutButton);
        logoutButton.addActionListener(this);
        right.add(logoutButton);

        footer.add(LoginFrame.createDisclaimerLabel(), BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    private void setupTableListeners() {
        donorTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (e.getValueIsAdjusting()) {
                    return;
                }
                int row = donorTable.getSelectedRow();
                if (row >= 0) {
                    donorIdField.setText((String) donorTableModel.getValueAt(row, 0));
                    donorNameField.setText((String) donorTableModel.getValueAt(row, 1));
                    donorAgeField.setText(String.valueOf(donorTableModel.getValueAt(row, 2)));
                    donorGenderCombo.setSelectedItem(donorTableModel.getValueAt(row, 3));
                    donorBgCombo.setSelectedItem(donorTableModel.getValueAt(row, 4));
                    donorPhoneField.setText((String) donorTableModel.getValueAt(row, 5));
                    donorCityField.setText((String) donorTableModel.getValueAt(row, 6));
                    donorAvailCombo.setSelectedItem(donorTableModel.getValueAt(row, 7));
                }
            }
        });

        requestTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (e.getValueIsAdjusting()) {
                    return;
                }
                int row = requestTable.getSelectedRow();
                if (row >= 0) {
                    selectedReqIdField.setText((String) requestTableModel.getValueAt(row, 0));
                    statusCombo.setSelectedItem(requestTableModel.getValueAt(row, 7));
                }
            }
        });
    }

    private void refreshDonorTable(List<Donor> donors) {
        donorTableModel.setRowCount(0);
        for (Donor d : donors) {
            donorTableModel.addRow(new Object[]{
                    d.getId(), d.getName(), d.getAge(), d.getGender(),
                    d.getBloodGroup(), d.getPhoneNumber(), d.getCity(), d.getAvailabilityText()
            });
        }
    }

    private void refreshRequestTable() {
        requestTableModel.setRowCount(0);
        for (BloodRequest req : requestService.getAll()) {
            String date = (req instanceof DonationRequest)
                    ? ((DonationRequest) req).getCreatedDate()
                    : "";
            requestTableModel.addRow(new Object[]{
                    req.getRequestId(), req.getPatientName(), req.getRequiredBloodGroup(),
                    req.getHospitalName(), req.getCity(), req.getContactNumber(),
                    req.getUnitsRequired(), req.getStatus(), date
            });
        }
    }

    private void clearDonorForm() {
        donorTable.clearSelection();
        donorIdField.setText(donorService.generateNextDonorId());
        donorNameField.setText("");
        donorAgeField.setText("");
        donorGenderCombo.setSelectedIndex(0);
        donorBgCombo.setSelectedIndex(0);
        donorPhoneField.setText("");
        donorCityField.setText("");
        donorAvailCombo.setSelectedIndex(0);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == searchDonorBtn) {
            String bg = (String) searchBgCombo.getSelectedItem();
            String city = searchCityField.getText().trim();
            List<Donor> matches = donorService.searchDonors(bg, city, false);
            refreshDonorTable(matches);
            if (matches.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No donors matched the search criteria.",
                        "Search Result", JOptionPane.INFORMATION_MESSAGE);
            }
        } else if (src == showAllDonorsBtn) {
            searchBgCombo.setSelectedIndex(0);
            searchCityField.setText("");
            refreshDonorTable(donorService.getAll());
        } else if (src == clearDonorBtn) {
            clearDonorForm();
        } else if (src == addDonorBtn) {
            addDonorAction();
        } else if (src == updateDonorBtn) {
            updateDonorAction();
        } else if (src == removeDonorBtn) {
            removeDonorAction();
        } else if (src == updateStatusBtn) {
            updateRequestStatusAction();
        } else if (src == refreshRequestsBtn) {
            refreshRequestTable();
        } else if (src == logoutButton) {
            donorService.saveToFile();
            requestService.saveToFile();
            new LoginFrame(fileManager, donorService, requestService).setVisible(true);
            dispose();
        }
    }

    private void addDonorAction() {
        String name = donorNameField.getText();
        String ageText = donorAgeField.getText();
        String gender = (String) donorGenderCombo.getSelectedItem();
        String bg = (String) donorBgCombo.getSelectedItem();
        String phone = donorPhoneField.getText();
        String city = donorCityField.getText();
        boolean available = "Available".equals(donorAvailCombo.getSelectedItem());

        try {
            int age = DonorService.parseAndValidateAge(ageText);
            DonorService.validateDonorFields(name, age, gender, bg, phone, city);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        addDonorBtn.setEnabled(false);
        SwingWorker<Donor, Void> worker = new SwingWorker<>() {
            @Override
            protected Donor doInBackground() throws Exception {
                return donorService.registerDonor(name, ageText, gender, bg, phone, city, available);
            }

            @Override
            protected void done() {
                addDonorBtn.setEnabled(true);
                try {
                    Donor created = get();
                    refreshDonorTable(donorService.getAll());
                    clearDonorForm();
                    JOptionPane.showMessageDialog(AdminFrame.this,
                            "Donor added: " + created.getId(),
                            "Donor Added", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(AdminFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Add Donor Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void updateDonorAction() {
        int row = donorTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a donor row from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = donorIdField.getText().trim();
        String name = donorNameField.getText();
        String ageText = donorAgeField.getText();
        String gender = (String) donorGenderCombo.getSelectedItem();
        String bg = (String) donorBgCombo.getSelectedItem();
        String phone = donorPhoneField.getText();
        String city = donorCityField.getText();
        boolean available = "Available".equals(donorAvailCombo.getSelectedItem());

        final int age;
        try {
            age = DonorService.parseAndValidateAge(ageText);
            DonorService.validateDonorFields(name, age, gender, bg, phone, city);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Donor updated = new Donor(id, name.trim(), age, gender, bg, phone.trim(), city.trim(), available);
        updateDonorBtn.setEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                donorService.update(updated);
                return null;
            }

            @Override
            protected void done() {
                updateDonorBtn.setEnabled(true);
                try {
                    get();
                    refreshDonorTable(donorService.getAll());
                    JOptionPane.showMessageDialog(AdminFrame.this,
                            "Donor " + id + " updated successfully.",
                            "Donor Updated", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(AdminFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Update Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void removeDonorAction() {
        int row = donorTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a donor row from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) donorTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove donor " + id + " from the directory?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        removeDonorBtn.setEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                donorService.delete(id);
                return null;
            }

            @Override
            protected void done() {
                removeDonorBtn.setEnabled(true);
                try {
                    get();
                    refreshDonorTable(donorService.getAll());
                    clearDonorForm();
                    JOptionPane.showMessageDialog(AdminFrame.this,
                            "Donor " + id + " removed.",
                            "Donor Removed", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(AdminFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Remove Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void updateRequestStatusAction() {
        String reqId = selectedReqIdField.getText().trim();
        if (reqId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a blood request row first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String newStatus = (String) statusCombo.getSelectedItem();

        updateStatusBtn.setEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                requestService.updateRequestStatus(reqId, newStatus);
                return null;
            }

            @Override
            protected void done() {
                updateStatusBtn.setEnabled(true);
                try {
                    get();
                    refreshRequestTable();
                    JOptionPane.showMessageDialog(AdminFrame.this,
                            "Request " + reqId + " status updated to " + newStatus + ".",
                            "Status Updated", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(AdminFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Status Update Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
