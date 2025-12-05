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

public class BookingPanel {
    private JPanel panel;
    private MainFrame mainFrame;
    private String userType;
    private JTextField startTimeField;
    private JTextField durationField;
    private JComboBox<String> vehicleTypeCombo;
    private double calculatedAmount = 0.0;

    public BookingPanel(MainFrame mainFrame, String userType) {
        this.mainFrame = mainFrame;
        this.userType = userType;
        createPanel();
    }

    private void createPanel() {
        if ("Admin".equals(userType)) {
            createAdminBookingPanel();
        } else {
            createUserBookingPanel();
        }
    }
// booking panel ui
    private void createAdminBookingPanel() {
        panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(mainFrame.getSecondaryColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("All Bookings - Admin View", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        panel.add(title, BorderLayout.NORTH);

        JTable bookingTable = createAdminBookingsTable();

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlsPanel.setBackground(mainFrame.getSecondaryColor());

        JButton refreshBtn = new JButton("Refresh Bookings");
        refreshBtn.setBackground(mainFrame.getPrimaryColor());
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> refreshAdminBookingsTable(bookingTable));

        controlsPanel.add(refreshBtn);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        centerPanel.add(controlsPanel, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);
    }

    private JTable createAdminBookingsTable() {
        String[] columns = {"Booking ID", "User", "Slot ID", "Number Plate", "Start Time", "Date", "Duration", "Vehicle Type", "Amount", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        loadAdminBookingsFromDB(model);
        return table;
    }

    private void loadAdminBookingsFromDB(DefaultTableModel model) {
        model.setRowCount(0);
        List<Object[]> bookings = DatabaseUtil.getBookings("", true);

        for (Object[] booking : bookings) {
            model.addRow(new Object[]{
                    booking[0], // booking_id
                    booking[1], // username
                    booking[2], // slot_id
                    booking[3], // number_plate
                    booking[4], // start_time
                    booking[5], // booking_date
                    String.format("%.1f hours", booking[6]), // duration_hours
                    booking[7], // vehicle_type
                    String.format("R %.2f", booking[8]), // amount
                    booking[9]  // status
            });
        }
    }

    private void refreshAdminBookingsTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadAdminBookingsFromDB(model);
        JOptionPane.showMessageDialog(mainFrame, "Bookings data refreshed!", "Refresh Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    private void createUserBookingPanel() {
        panel = new JPanel(new GridBagLayout());
        panel.setBackground(mainFrame.getSecondaryColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Make a Booking", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Slot ID:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> slotIdCombo = new JComboBox<>();
        loadAvailableSlots(slotIdCombo);
        panel.add(slotIdCombo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Number Plate:"), gbc);
        gbc.gridx = 1;
        JTextField numberPlateField = new JTextField(15);
        panel.add(numberPlateField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Start Time (HH:mm):"), gbc);
        gbc.gridx = 1;
        this.startTimeField = new JTextField(new SimpleDateFormat("HH:mm").format(new Date()), 15);
        panel.add(this.startTimeField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(new JLabel("Date (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()), 15);
        panel.add(dateField, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        panel.add(new JLabel("Booking Duration (Hours):"), gbc);
        gbc.gridx = 1;
        this.durationField = new JTextField("2", 15);
        panel.add(this.durationField, gbc);

        gbc.gridy = 6;
        gbc.gridx = 0;
        panel.add(new JLabel("Vehicle Type:"), gbc);
        gbc.gridx = 1;
        this.vehicleTypeCombo = new JComboBox<>(new String[]{"Car", "Motorcycle", "Truck", "Electric Vehicle"});
        panel.add(this.vehicleTypeCombo, gbc);

        // Add calculated amount display
        gbc.gridy = 7;
        gbc.gridx = 0;
        panel.add(new JLabel("Calculated Amount:"), gbc);
        gbc.gridx = 1;
        JLabel amountLabel = new JLabel("R 0.00");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        amountLabel.setForeground(mainFrame.getPrimaryColor());
        panel.add(amountLabel, gbc);

        gbc.gridy = 8;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(mainFrame.getSecondaryColor());

        JButton calculateBtn = new JButton("Calculate Amount");
        JButton confirmBookingBtn = new JButton("Confirm Booking & Proceed to Payment");

        calculateBtn.setBackground(new Color(70, 130, 180));
        confirmBookingBtn.setBackground(mainFrame.getPrimaryColor());

        calculateBtn.setForeground(Color.WHITE);
        confirmBookingBtn.setForeground(Color.WHITE);

        calculateBtn.setFocusPainted(false);
        confirmBookingBtn.setFocusPainted(false);

        buttonPanel.add(calculateBtn);
        buttonPanel.add(confirmBookingBtn);
        panel.add(buttonPanel, gbc);

        // Calculate amount button
        calculateBtn.addActionListener(e -> {
            try {
                double duration = Double.parseDouble(durationField.getText());
                if (duration <= 0.0) {
                    throw new NumberFormatException();
                }

                // Calculate amount based on vehicle type and duration
                double basePrice = switch ((String) vehicleTypeCombo.getSelectedItem()) {
                    case "Car" -> 50.0;
                    case "Motorcycle" -> 20.0;
                    case "Truck" -> 90.0;
                    case "Electric Vehicle" -> 30.0;
                    default -> 0.0;
                };

                calculatedAmount = basePrice * duration;
                amountLabel.setText(String.format("R %.2f", calculatedAmount));
                amountLabel.setForeground(new Color(0, 128, 0)); // Green color

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please enter a valid positive number for duration.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Confirm booking button - THIS IS THE UPDATED PART WITH NAVIGATION CALL
        confirmBookingBtn.addActionListener(e -> {
            try {
                if (numberPlateField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Please enter number plate.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double duration = Double.parseDouble(durationField.getText());
                if (duration <= 0.0) {
                    throw new NumberFormatException();
                }

                String selectedSlotId = (String) slotIdCombo.getSelectedItem();
                if (selectedSlotId == null || selectedSlotId.equals("No available slots")) {
                    JOptionPane.showMessageDialog(panel, "No available slots to book.", "Booking Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Calculate amount if not already calculated
                if (calculatedAmount == 0.0) {
                    double basePrice = switch ((String) vehicleTypeCombo.getSelectedItem()) {
                        case "Car" -> 50.0;
                        case "Motorcycle" -> 20.0;
                        case "Truck" -> 90.0;
                        case "Electric Vehicle" -> 30.0;
                        default -> 0.0;
                    };
                    calculatedAmount = basePrice * duration;
                }

                String vehicleType = (String) vehicleTypeCombo.getSelectedItem();

                boolean bookingSuccess = DatabaseUtil.createBooking(
                        selectedSlotId,
                        mainFrame.getCurrentUserName(),
                        numberPlateField.getText().trim(),
                        startTimeField.getText(),
                        dateField.getText(),
                        duration,
                        vehicleType,
                        calculatedAmount
                );

                if (bookingSuccess) {


                    // Store the amount for payment panel
                    PaymentData.setBookingAmount(calculatedAmount);
                    // Store the amount for payment panel
                    System.out.println("DEBUG: Setting PaymentData amount to: R " + calculatedAmount);
                    PaymentData.setBookingAmount(calculatedAmount);

                    // Verify it was set
                    System.out.println("DEBUG: PaymentData amount after setting: R " + PaymentData.getBookingAmount());

                    int option = JOptionPane.showConfirmDialog(panel,
                            "Booking confirmed!\n\n" +
                                    "Slot: " + selectedSlotId + "\n" +
                                    "Duration: " + duration + " hours\n" +
                                    "Vehicle Type: " + vehicleType + "\n" +
                                    "Amount Due: R " + String.format("%.2f", calculatedAmount) + "\n\n" +
                                    "Proceed to payment now?",
                            "Booking Success",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.INFORMATION_MESSAGE);

                    if (option == JOptionPane.YES_OPTION) {
                        // NAVIGATION CALL - This is the key part that was missing
                        if (mainFrame.getDashboardPanel() != null) {
                            mainFrame.getDashboardPanel().showPaymentsPanel();
                        } else {
                            // Fallback if navigation fails
                            JOptionPane.showMessageDialog(panel,
                                    "Booking successful! Please navigate to Payments tab manually to complete your payment.",
                                    "Booking Complete",
                                    JOptionPane.INFORMATION_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(panel,
                                "Booking successful! You can make payment later from the Payments tab.",
                                "Booking Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                    }

                    // Refresh available slots
                    loadAvailableSlots(slotIdCombo);

                    // Reset form
                    numberPlateField.setText("");
                    amountLabel.setText("R 0.00");
                    amountLabel.setForeground(mainFrame.getPrimaryColor());
                    calculatedAmount = 0.0;
                } else {
                    JOptionPane.showMessageDialog(panel, "Booking failed. Please try again.", "Booking Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please enter a valid positive number for duration.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
//loads available slots
    private void loadAvailableSlots(JComboBox<String> slotCombo) {
        slotCombo.removeAllItems();
        List<String> availableSlots = DatabaseUtil.getAvailableSlots();

        if (availableSlots.isEmpty()) {
            slotCombo.addItem("No available slots");
        } else {
            for (String slot : availableSlots) {
                slotCombo.addItem(slot);
            }
        }
    }

    public JPanel getPanel() {
        return panel;
    }
}
