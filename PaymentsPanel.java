import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PaymentsPanel {
    private JPanel panel;
    private MainFrame mainFrame;
    private String userType;
    private JTextField userField;
    private JTextField amountField;
    private JTextField referenceField;

    public PaymentsPanel(MainFrame mainFrame, String userType) {
        this.mainFrame = mainFrame;
        this.userType = userType;
        createPanel();
    }

    private void createPanel() {
        if ("Admin".equals(userType)) {
            createAdminPaymentsPanel();
        } else {
            createUserPaymentsPanel();
        }
    }

    private void createAdminPaymentsPanel() {
        panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(mainFrame.getSecondaryColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("All Payments - Admin View", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        panel.add(title, BorderLayout.NORTH);

        JTable paymentTable = createAdminPaymentsTable();

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlsPanel.setBackground(mainFrame.getSecondaryColor());

        JButton refreshBtn = new JButton("Refresh Payments");
        JButton updateStatusBtn = new JButton("Update Status");
        JButton viewDetailsBtn = new JButton("View Details");

        refreshBtn.setBackground(mainFrame.getPrimaryColor());
        updateStatusBtn.setBackground(mainFrame.getPrimaryColor());
        viewDetailsBtn.setBackground(new Color(70, 130, 180));

        refreshBtn.setForeground(Color.WHITE);
        updateStatusBtn.setForeground(Color.WHITE);
        viewDetailsBtn.setForeground(Color.WHITE);

        refreshBtn.setFocusPainted(false);
        updateStatusBtn.setFocusPainted(false);
        viewDetailsBtn.setFocusPainted(false);

        controlsPanel.add(refreshBtn);
        controlsPanel.add(updateStatusBtn);
        controlsPanel.add(viewDetailsBtn);

        refreshBtn.addActionListener(e -> refreshAdminPaymentsTable(paymentTable));
        updateStatusBtn.addActionListener(e -> updatePaymentStatus(paymentTable));
        viewDetailsBtn.addActionListener(e -> viewPaymentDetails(paymentTable));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);
        centerPanel.add(controlsPanel, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);
    }

    private JTable createAdminPaymentsTable() {
        String[] columns = {"Payment ID", "Username", "Amount", "Payment Method", "Reference", "Status", "Payment Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        loadAdminPaymentsFromDB(model);
        return table;
    }

    private void loadAdminPaymentsFromDB(DefaultTableModel model) {
        model.setRowCount(0);
        List<Object[]> payments = DatabaseUtil.getPayments(true, "");

        for (Object[] payment : payments) {
            String paymentDate = payment[6].toString();
            if (paymentDate.length() > 16) {
                paymentDate = paymentDate.substring(0, 16);
            }

            model.addRow(new Object[]{
                    payment[0], // payment_id
                    payment[1], // username
                    String.format("R %.2f", payment[2]), // amount
                    payment[3], // payment_method
                    payment[4], // payment_reference
                    payment[5], // payment_status
                    paymentDate  // payment_date
            });
        }
    }

    private void refreshAdminPaymentsTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadAdminPaymentsFromDB(model);
        JOptionPane.showMessageDialog(mainFrame, "Payments data refreshed!", "Refresh Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updatePaymentStatus(JTable paymentTable) {
        int selectedRow = paymentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a payment first", "No Selection", JOptionPane.WARNING_MESSAGE);
        } else {
            int paymentId = (Integer) paymentTable.getValueAt(selectedRow, 0);
            String username = (String) paymentTable.getValueAt(selectedRow, 1);
            String currentStatus = (String) paymentTable.getValueAt(selectedRow, 5);
            String amount = (String) paymentTable.getValueAt(selectedRow, 2);

            String[] statusOptions = {"Completed", "Pending", "Failed", "Refunded"};
            JComboBox<String> statusCombo = new JComboBox<>(statusOptions);
            statusCombo.setSelectedItem(currentStatus);

            int result = JOptionPane.showConfirmDialog(mainFrame,
                    new Object[]{"Payment ID: " + paymentId + "\nUser: " + username + "\nAmount: " + amount + "\n\nSelect new status:", statusCombo},
                    "Update Payment Status",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                String newStatus = (String) statusCombo.getSelectedItem();
                JOptionPane.showMessageDialog(mainFrame, "Payment status updated to: " + newStatus, "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAdminPaymentsTable(paymentTable);
            }
        }
    }

    private void viewPaymentDetails(JTable paymentTable) {
        int selectedRow = paymentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a payment first", "No Selection", JOptionPane.WARNING_MESSAGE);
        } else {
            int paymentId = (Integer) paymentTable.getValueAt(selectedRow, 0);
            String username = (String) paymentTable.getValueAt(selectedRow, 1);
            String amount = (String) paymentTable.getValueAt(selectedRow, 2);
            String paymentMethod = (String) paymentTable.getValueAt(selectedRow, 3);
            String reference = (String) paymentTable.getValueAt(selectedRow, 4);
            String status = (String) paymentTable.getValueAt(selectedRow, 5);
            String paymentDate = (String) paymentTable.getValueAt(selectedRow, 6);

            String message = String.format("Payment Details:\n\nPayment ID: %d\nUsername: %s\nAmount: %s\nPayment Method: %s\nReference: %s\nStatus: %s\nDate: %s",
                    paymentId, username, amount, paymentMethod, reference, status, paymentDate);

            JOptionPane.showMessageDialog(mainFrame, message, "Payment Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void createUserPaymentsPanel() {
        panel = new JPanel(new GridBagLayout());
        panel.setBackground(mainFrame.getSecondaryColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Payment Processing", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("User:"), gbc);
        gbc.gridx = 1;
        this.userField = new JTextField(mainFrame.getCurrentUserName(), 15);
        this.userField.setEditable(false);
        panel.add(this.userField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Amount (R):"), gbc);
        gbc.gridx = 1;
        this.amountField = new JTextField("0.00", 15);
        this.amountField.setEditable(false);
        panel.add(this.amountField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Payment Method:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> paymentMethodCombo = new JComboBox<>(new String[]{"Credit Card", "Mobile Pay", "Cash"});
        panel.add(paymentMethodCombo, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(new JLabel("Payment Reference:"), gbc);
        gbc.gridx = 1;
        this.referenceField = new JTextField(generatePaymentReference(), 15);
        this.referenceField.setEditable(false);
        panel.add(this.referenceField, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(mainFrame.getSecondaryColor());

        JButton refreshAmountBtn = new JButton("Refresh Amount");
        JButton payBtn = new JButton("Confirm Payment");

        refreshAmountBtn.setBackground(new Color(70, 130, 180));
        payBtn.setBackground(mainFrame.getPrimaryColor());

        refreshAmountBtn.setForeground(Color.WHITE);
        payBtn.setForeground(Color.WHITE);

        refreshAmountBtn.setFocusPainted(false);
        payBtn.setFocusPainted(false);

        buttonPanel.add(refreshAmountBtn);
        buttonPanel.add(payBtn);
        panel.add(buttonPanel, gbc);

        // Refresh amount button
        refreshAmountBtn.addActionListener(e -> {
            refreshAmount();
        });

        // Pay button
        payBtn.addActionListener(e -> {
            processPayment(paymentMethodCombo);
        });

        // Initial load of amount
        refreshAmount();
    }

    private void refreshAmount() {
        System.out.println("=== REFRESHING PAYMENT AMOUNT ===");

        // Method 1: Check PaymentData first
        double paymentDataAmount = PaymentData.getBookingAmount();
        System.out.println("PaymentData amount: R " + paymentDataAmount);

        if (paymentDataAmount > 0) {
            // Store as plain number without "R" prefix for easier parsing
            amountField.setText(String.format("%.2f", paymentDataAmount));
            amountField.setForeground(new Color(0, 128, 0)); // Green
            System.out.println("Set amount from PaymentData: " + paymentDataAmount);
            return;
        }

        // Method 2: Check database for latest booking
        try {
            double latestAmount = getLatestBookingAmount();
            System.out.println("Database latest booking amount: R " + latestAmount);

            if (latestAmount > 0) {
                // Store as plain number without "R" prefix
                amountField.setText(String.format("%.2f", latestAmount));
                amountField.setForeground(new Color(0, 128, 0)); // Green
                System.out.println("Set amount from database: " + latestAmount);
            } else {
                amountField.setText("0.00");
                amountField.setForeground(Color.BLACK);
                System.out.println("No pending booking found, set amount to 0.00");
            }
        } catch (Exception e) {
            System.out.println("Error getting latest booking amount: " + e.getMessage());
            amountField.setText("0.00");
            amountField.setForeground(Color.BLACK);
        }
    }

    // NEW: Separate method to process payment
    private void processPayment(JComboBox<String> paymentMethodCombo) {
        String username = userField.getText().trim();
        String amountText = amountField.getText().trim();
        String paymentMethod = (String) paymentMethodCombo.getSelectedItem();
        String reference = referenceField.getText();

        // Validate amount field is not empty
        if (amountText.isEmpty() || "0.00".equals(amountText)) {
            JOptionPane.showMessageDialog(panel,
                    "Please refresh the amount first or ensure you have a booking to pay for.",
                    "No Amount",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double amount = parseAmount(amountText);

            if (amount <= 0) {
                JOptionPane.showMessageDialog(panel,
                        "Amount must be greater than 0. Please refresh the amount.",
                        "Invalid Amount",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean paymentSuccess = DatabaseUtil.processPayment(username, amount, paymentMethod, reference);
            if (paymentSuccess) {
                JOptionPane.showMessageDialog(panel,
                        "Payment Successful!\n\n" +
                                "User: " + username + "\n" +
                                "Amount: R " + String.format("%.2f", amount) + "\n" +
                                "Method: " + paymentMethod + "\n" +
                                "Reference: " + reference,
                        "Payment Success",
                        JOptionPane.INFORMATION_MESSAGE);

                // Clear the booking amount after successful payment
                PaymentData.clear();

                // Reset form
                referenceField.setText(generatePaymentReference());
                refreshAmount(); // Refresh to show 0.00 after payment
            } else {
                JOptionPane.showMessageDialog(panel,
                        "Payment processing failed. Please try again.",
                        "Payment Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Invalid amount format: " + amountText + "\n\nPlease enter a valid amount (e.g., 50.00 or 50)",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(panel,
                    "An error occurred: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private double getLatestBookingAmount() {
        String username = mainFrame.getCurrentUserName();
        List<Object[]> bookings = DatabaseUtil.getBookings(username, false);

        System.out.println("Found " + bookings.size() + " bookings for user: " + username);

        if (!bookings.isEmpty()) {
            // Get the most recent booking (first in the list since it's sorted by timestamp DESC)
            Object[] latestBooking = bookings.get(0);

            // Debug: Print all booking details
            System.out.println("Latest booking details:");
            for (int i = 0; i < latestBooking.length; i++) {
                System.out.println("  [" + i + "]: " + latestBooking[i]);
            }

            // Check if booking is still in 'Confirmed' status (not yet paid)
            String status = (String) latestBooking[8]; // status is at index 8 for user bookings
            System.out.println("Booking status: " + status);

            if ("Confirmed".equals(status)) {
                // amount is at index 7 for user bookings
                double amount = (Double) latestBooking[7];
                System.out.println("Found confirmed booking with amount: R " + amount);
                return amount;
            } else {
                System.out.println("Latest booking is not in 'Confirmed' status, status is: " + status);
            }
        }

        System.out.println("No confirmed bookings found");
        return 0.0;
    }

    private double parseAmount(String amountText) throws NumberFormatException {
        if (amountText == null || amountText.trim().isEmpty()) {
            throw new NumberFormatException("Amount cannot be empty");
        }

        // Remove any currency symbols and whitespace
        String cleanedAmount = amountText.replaceAll("[R$€£\\s]", "").trim();

        // Debug output to see what's being parsed
        System.out.println("Original amount: '" + amountText + "'");
        System.out.println("Cleaned amount: '" + cleanedAmount + "'");

        try {
            // Handle both comma and dot decimal separators
            if (cleanedAmount.contains(",") && !cleanedAmount.contains(".")) {
                // Replace comma with dot for parsing
                cleanedAmount = cleanedAmount.replace(",", ".");
            }

            return Double.parseDouble(cleanedAmount);
        } catch (NumberFormatException e) {
            System.err.println("Failed to parse amount: '" + cleanedAmount + "'");
            throw new NumberFormatException("Please enter a valid amount format (e.g., 50,00 or 50.00)");
        }
    }
    private String generatePaymentReference() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        String random = String.valueOf((int) (Math.random() * 1000));
        return "PAY-" + timestamp + "-" + random;
    }

    public JPanel getPanel() {
        return panel;
    }
}