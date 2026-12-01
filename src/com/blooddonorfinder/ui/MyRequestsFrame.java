package com.blooddonorfinder.ui;

import com.blooddonorfinder.model.BloodRequest;
import com.blooddonorfinder.model.DonationRequest;
import com.blooddonorfinder.service.RequestService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Displays blood requests submitted by the current user and lets them cancel pending requests.
 */
public class MyRequestsFrame extends JFrame implements ActionListener, ListSelectionListener {

    private static final long serialVersionUID = 1L;

    private final RequestService requestService;
    private final String userPhone;

    private final DefaultTableModel tableModel;
    private final JTable requestsTable;
    private final JLabel selectedLabel = new JLabel("Select a request row to cancel.");
    private final JButton cancelButton = new JButton("Cancel Selected Request");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton closeButton = new JButton("Close");

    public MyRequestsFrame(JFrame parent, RequestService requestService, String userPhone) {
        this.requestService = requestService;
        this.userPhone = userPhone;

        String[] columns = {
                "Request ID", "Patient Name", "Blood Group", "Hospital",
                "City", "Contact", "Units", "Status", "Date"
        };
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.requestsTable = new JTable(tableModel);
        requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestsTable.getSelectionModel().addListSelectionListener(this);
        LoginFrame.styleTable(requestsTable);

        setTitle("My Blood Requests");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(920, 460);
        setMinimumSize(new Dimension(820, 400));
        setLocationRelativeTo(parent);
        getContentPane().setBackground(LoginFrame.BG_LIGHT);
        setLayout(new BorderLayout(10, 10));

        add(LoginFrame.createHeaderPanel("My Blood Requests",
                "Requests submitted under phone: " + userPhone), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        cancelButton.setEnabled(false);
        loadRequests();
    }

    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(LoginFrame.BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 16, 4, 16));

        JScrollPane scrollPane = new JScrollPane(requestsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(LoginFrame.BORDER_GRAY));

        selectedLabel.setFont(LoginFrame.SUBTITLE_FONT);
        selectedLabel.setForeground(Color.DARK_GRAY);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(selectedLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(LoginFrame.BG_LIGHT);

        LoginFrame.styleDangerButton(cancelButton);
        LoginFrame.styleSecondaryButton(refreshButton);
        LoginFrame.styleSecondaryButton(closeButton);

        cancelButton.addActionListener(this);
        refreshButton.addActionListener(this);
        closeButton.addActionListener(this);

        panel.add(cancelButton);
        panel.add(refreshButton);
        panel.add(closeButton);
        return panel;
    }

    public void loadRequests() {
        tableModel.setRowCount(0);
        List<BloodRequest> list = requestService.getRequestsByUserPhone(userPhone);
        for (BloodRequest req : list) {
            String date = (req instanceof DonationRequest)
                    ? ((DonationRequest) req).getCreatedDate()
                    : "";
            tableModel.addRow(new Object[]{
                    req.getRequestId(),
                    req.getPatientName(),
                    req.getRequiredBloodGroup(),
                    req.getHospitalName(),
                    req.getCity(),
                    req.getContactNumber(),
                    req.getUnitsRequired(),
                    req.getStatus(),
                    date
            });
        }
        cancelButton.setEnabled(false);
        if (list.isEmpty()) {
            selectedLabel.setText("No blood requests found for your account.");
        } else {
            selectedLabel.setText("Showing " + list.size() + " request(s). Select a row to cancel.");
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        int row = requestsTable.getSelectedRow();
        if (row >= 0) {
            String reqId = (String) tableModel.getValueAt(row, 0);
            String status = (String) tableModel.getValueAt(row, 7);
            selectedLabel.setText("Selected: " + reqId + " (Status: " + status + ")");
            cancelButton.setEnabled(!"Cancelled".equalsIgnoreCase(status)
                    && !"Fulfilled".equalsIgnoreCase(status));
        } else {
            cancelButton.setEnabled(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == closeButton) {
            dispose();
        } else if (e.getSource() == refreshButton) {
            loadRequests();
        } else if (e.getSource() == cancelButton) {
            cancelSelectedRequest();
        }
    }

    private void cancelSelectedRequest() {
        int row = requestsTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String requestId = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel blood request " + requestId + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        cancelButton.setEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                requestService.cancelRequest(requestId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    loadRequests();
                    JOptionPane.showMessageDialog(MyRequestsFrame.this,
                            "Request " + requestId + " has been cancelled.",
                            "Request Cancelled", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(MyRequestsFrame.this,
                            cause != null ? cause.getMessage() : ex.getMessage(),
                            "Cancellation Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
