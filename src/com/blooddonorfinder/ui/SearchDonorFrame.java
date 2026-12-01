package com.blooddonorfinder.ui;

import com.blooddonorfinder.model.Donor;
import com.blooddonorfinder.service.DonorService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Allows users to search for available blood donors by blood group and city.
 */
public class SearchDonorFrame extends JFrame implements ActionListener, ItemListener {

    private static final long serialVersionUID = 1L;

    private final DonorService donorService;

    private final JComboBox<String> bloodGroupCombo;
    private final JTextField cityField = new JTextField(16);
    private final JButton searchButton = new JButton("Search");
    private final JButton resetButton = new JButton("Show All Available");
    private final JButton closeButton = new JButton("Close");
    private final JLabel statusLabel = new JLabel("Showing all available donors.");

    private final DefaultTableModel tableModel;
    private final JTable resultsTable;

    public SearchDonorFrame(JFrame parent, DonorService donorService) {
        this.donorService = donorService;

        String[] options = new String[DonorService.BLOOD_GROUPS.length + 1];
        options[0] = "All";
        System.arraycopy(DonorService.BLOOD_GROUPS, 0, options, 1, DonorService.BLOOD_GROUPS.length);
        this.bloodGroupCombo = new JComboBox<>(options);

        String[] columns = {"Donor ID", "Donor Name", "Blood Group", "City", "Phone Number", "Availability"};
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.resultsTable = new JTable(tableModel);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        LoginFrame.styleTable(resultsTable);

        setTitle("Find Blood Donors");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 480);
        setMinimumSize(new Dimension(680, 420));
        setLocationRelativeTo(parent);
        getContentPane().setBackground(LoginFrame.BG_LIGHT);
        setLayout(new BorderLayout(10, 10));

        add(LoginFrame.createHeaderPanel("Find Available Blood Donors",
                "Search available donors by blood group and/or city"), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildFooterPanel(), BorderLayout.SOUTH);

        performSearch(false);
    }

    private JPanel buildCenterPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBackground(LoginFrame.BG_LIGHT);
        container.setBorder(new EmptyBorder(10, 16, 4, 16));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY),
                new EmptyBorder(4, 10, 4, 10)));

        JLabel bgLabel = new JLabel("Blood Group:");
        bgLabel.setFont(LoginFrame.LABEL_FONT);
        bloodGroupCombo.setFont(LoginFrame.INPUT_FONT);
        bloodGroupCombo.addItemListener(this);

        JLabel cityLabel = new JLabel("City:");
        cityLabel.setFont(LoginFrame.LABEL_FONT);
        cityField.setFont(LoginFrame.INPUT_FONT);

        LoginFrame.stylePrimaryButton(searchButton);
        LoginFrame.styleSecondaryButton(resetButton);
        searchButton.addActionListener(this);
        resetButton.addActionListener(this);

        filterPanel.add(bgLabel);
        filterPanel.add(bloodGroupCombo);
        filterPanel.add(cityLabel);
        filterPanel.add(cityField);
        filterPanel.add(searchButton);
        filterPanel.add(resetButton);

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY));

        statusLabel.setFont(LoginFrame.SUBTITLE_FONT);
        statusLabel.setForeground(Color.DARK_GRAY);

        container.add(filterPanel, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        container.add(statusLabel, BorderLayout.SOUTH);
        return container;
    }

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout(8, 4));
        footer.setBackground(LoginFrame.BG_LIGHT);
        footer.setBorder(new EmptyBorder(0, 16, 10, 16));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setBackground(LoginFrame.BG_LIGHT);
        LoginFrame.styleSecondaryButton(closeButton);
        closeButton.addActionListener(this);
        btnRow.add(closeButton);

        footer.add(LoginFrame.createDisclaimerLabel(), BorderLayout.WEST);
        footer.add(btnRow, BorderLayout.EAST);
        return footer;
    }

    public void performSearch(boolean showEmptyDialog) {
        String selectedBg = (String) bloodGroupCombo.getSelectedItem();
        String city = cityField.getText().trim();

        List<Donor> matches;
        if (city.isEmpty()) {
            matches = donorService.searchDonors(selectedBg);
        } else {
            matches = donorService.searchDonors(selectedBg, city);
        }

        tableModel.setRowCount(0);
        for (Donor donor : matches) {
            tableModel.addRow(new Object[]{
                    donor.getId(),
                    donor.getName(),
                    donor.getBloodGroup(),
                    donor.getCity(),
                    donor.getPhoneNumber(),
                    donor.getAvailabilityText()
            });
        }

        if (matches.isEmpty()) {
            statusLabel.setText("No available donors matched your search criteria.");
            if (showEmptyDialog) {
                JOptionPane.showMessageDialog(this,
                        "No available donors found for the selected blood group and city.",
                        "No Matching Donors", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            statusLabel.setText("Found " + matches.size() + " available donor(s).");
        }
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getStateChange() == ItemEvent.SELECTED) {
            performSearch(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton) {
            performSearch(true);
        } else if (e.getSource() == resetButton) {
            bloodGroupCombo.setSelectedIndex(0);
            cityField.setText("");
            performSearch(false);
        } else if (e.getSource() == closeButton) {
            dispose();
        }
    }
}
