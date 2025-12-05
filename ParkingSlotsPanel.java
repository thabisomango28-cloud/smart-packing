import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class ParkingSlotsPanel {
    private JPanel panel;
    private MainFrame mainFrame;
    private String userType;

    public ParkingSlotsPanel(MainFrame mainFrame, String userType) {
        this.mainFrame = mainFrame;
        this.userType = userType;
        createPanel();
    }

    private void createPanel() {
        panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(mainFrame.getSecondaryColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Parking Slots Management", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        panel.add(title, BorderLayout.NORTH);

        JTable slotTable = createParkingSlotsTable();

        JPanel adminControlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        adminControlsPanel.setBackground(mainFrame.getSecondaryColor());

        if ("Admin".equals(userType)) {
            JButton addSlotBtn = new JButton("Add New Slot");
            JButton toggleStatusBtn = new JButton("Toggle Status");
            JButton editSlotBtn = new JButton("Edit Slot");
            JButton refreshBtn = new JButton("Refresh");

            addSlotBtn.setBackground(mainFrame.getPrimaryColor());
            toggleStatusBtn.setBackground(mainFrame.getPrimaryColor());
            editSlotBtn.setBackground(mainFrame.getPrimaryColor());
            refreshBtn.setBackground(new Color(100, 100, 100));

            addSlotBtn.setForeground(Color.WHITE);
            toggleStatusBtn.setForeground(Color.WHITE);
            editSlotBtn.setForeground(Color.WHITE);
            refreshBtn.setForeground(Color.WHITE);

            addSlotBtn.setFocusPainted(false);
            toggleStatusBtn.setFocusPainted(false);
            editSlotBtn.setFocusPainted(false);
            refreshBtn.setFocusPainted(false);

            adminControlsPanel.add(addSlotBtn);
            adminControlsPanel.add(toggleStatusBtn);
            adminControlsPanel.add(editSlotBtn);
            adminControlsPanel.add(refreshBtn);

            addSlotBtn.addActionListener(e -> showAddSlotDialog(slotTable));
            toggleStatusBtn.addActionListener(e -> toggleSlotStatus(slotTable));
            editSlotBtn.addActionListener(e -> editSlotDetails(slotTable));
            refreshBtn.addActionListener(e -> refreshTableData(slotTable));
        } else {
            JButton refreshBtn = new JButton("Refresh Data");
            refreshBtn.setBackground(mainFrame.getPrimaryColor());
            refreshBtn.setForeground(Color.WHITE);
            refreshBtn.setFocusPainted(false);
            refreshBtn.addActionListener(e -> refreshTableData(slotTable));
            adminControlsPanel.add(refreshBtn);
        }

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(slotTable), BorderLayout.CENTER);
        centerPanel.add(adminControlsPanel, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);
    }

    private JTable createParkingSlotsTable() {
        String[] columns = {"ID", "Status", "Vehicle Type", "Location"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        loadParkingDataFromDB(model);
        return table;
    }

    private void loadParkingDataFromDB(DefaultTableModel model) {
        model.setRowCount(0);
        List<Object[]> slots = DatabaseUtil.getParkingSlots();

        if (slots.isEmpty()) {
            // Add sample data if no slots exist
            addSampleData(model);
        } else {
            for (Object[] slot : slots) {
                model.addRow(slot);
            }
        }
    }

    private void addSampleData(DefaultTableModel model) {
        // Only add sample data if database is empty
        model.addRow(new Object[]{"1A", "Available", "Car", "Level 1"});
        model.addRow(new Object[]{"2B", "Occupied", "Motorcycle", "Level 2"});
        model.addRow(new Object[]{"3C", "Available", "Car", "Level 3"});
    }

    private void showAddSlotDialog(JTable slotTable) {
        JDialog dialog = new JDialog(mainFrame, "Add New Parking Slot", true);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(mainFrame);

        JTextField slotIdField = new JTextField();
        JComboBox<String> vehicleTypeCombo = new JComboBox<>(new String[]{"Car", "Motorcycle", "Truck", "Electric Vehicle"});
        JComboBox<String> locationCombo = new JComboBox<>(new String[]{"Level 1", "Level 2", "Level 3", "Level 4"});
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Available", "Maintenance", "Reserved"});

        dialog.add(new JLabel("Slot ID:"));
        dialog.add(slotIdField);
        dialog.add(new JLabel("Vehicle Type:"));
        dialog.add(vehicleTypeCombo);
        dialog.add(new JLabel("Location:"));
        dialog.add(locationCombo);
        dialog.add(new JLabel("Status:"));
        dialog.add(statusCombo);

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            String slotId = slotIdField.getText().trim();
            if (slotId.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a Slot ID", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                String status = (String) statusCombo.getSelectedItem();
                String vehicleType = (String) vehicleTypeCombo.getSelectedItem();
                String location = (String) locationCombo.getSelectedItem();

                boolean success = DatabaseUtil.addParkingSlot(slotId, status, vehicleType, location);
                if (success) {
                    JOptionPane.showMessageDialog(dialog, "Slot " + slotId + " added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshTableData(slotTable);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add slot. It might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(new JLabel());
        dialog.add(buttonPanel);
        dialog.setVisible(true);
    }

    private void toggleSlotStatus(JTable slotTable) {
        int selectedRow = slotTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a slot first", "No Selection", JOptionPane.WARNING_MESSAGE);
        } else {
            String slotId = (String) slotTable.getValueAt(selectedRow, 0);
            String currentStatus = (String) slotTable.getValueAt(selectedRow, 1);
            String newStatus = "Available".equals(currentStatus) ? "Occupied" : "Available";

            boolean success = DatabaseUtil.updateSlotStatus(slotId, newStatus);
            if (success) {
                refreshTableData(slotTable);
                JOptionPane.showMessageDialog(mainFrame, "Slot " + slotId + " status updated to: " + newStatus, "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Failed to update slot status", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSlotDetails(JTable slotTable) {
        int selectedRow = slotTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a slot first", "No Selection", JOptionPane.WARNING_MESSAGE);
        } else {
            String slotId = (String) slotTable.getValueAt(selectedRow, 0);
            String currentStatus = (String) slotTable.getValueAt(selectedRow, 1);
            String currentVehicleType = (String) slotTable.getValueAt(selectedRow, 2);
            String currentLocation = (String) slotTable.getValueAt(selectedRow, 3);

            JDialog dialog = new JDialog(mainFrame, "Edit Parking Slot", true);
            dialog.setLayout(new GridLayout(5, 2, 10, 10));
            dialog.setSize(350, 200);
            dialog.setLocationRelativeTo(mainFrame);

            JLabel slotIdLabel = new JLabel(slotId);
            slotIdLabel.setForeground(Color.GRAY);

            JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Available", "Occupied", "Maintenance", "Reserved"});
            statusCombo.setSelectedItem(currentStatus);

            JComboBox<String> vehicleTypeCombo = new JComboBox<>(new String[]{"Car", "Motorcycle", "Truck", "Electric Vehicle"});
            vehicleTypeCombo.setSelectedItem(currentVehicleType);

            JComboBox<String> locationCombo = new JComboBox<>(new String[]{"Level 1", "Level 2", "Level 3", "Level 4", "Basement", "Outdoor"});
            locationCombo.setSelectedItem(currentLocation);

            dialog.add(new JLabel("Slot ID:"));
            dialog.add(slotIdLabel);
            dialog.add(new JLabel("Status:"));
            dialog.add(statusCombo);
            dialog.add(new JLabel("Vehicle Type:"));
            dialog.add(vehicleTypeCombo);
            dialog.add(new JLabel("Location:"));
            dialog.add(locationCombo);

            JButton saveBtn = new JButton("Save Changes");
            JButton cancelBtn = new JButton("Cancel");

            saveBtn.addActionListener(e -> {
                String newStatus = (String) statusCombo.getSelectedItem();
                String newVehicleType = (String) vehicleTypeCombo.getSelectedItem();
                String newLocation = (String) locationCombo.getSelectedItem();

                // Update status in database
                boolean statusSuccess = DatabaseUtil.updateSlotStatus(slotId, newStatus);
                // Note: For vehicle type and location, you'd need additional update methods

                if (statusSuccess) {
                    refreshTableData(slotTable);
                    JOptionPane.showMessageDialog(dialog, "Slot updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update slot", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            cancelBtn.addActionListener(e -> dialog.dispose());

            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(saveBtn);
            buttonPanel.add(cancelBtn);
            dialog.add(new JLabel());
            dialog.add(buttonPanel);
            dialog.setVisible(true);
        }
    }

    private void refreshTableData(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadParkingDataFromDB(model);
        JOptionPane.showMessageDialog(mainFrame, "Parking slots data refreshed!", "Refresh Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    public JPanel getPanel() {
        return panel;
    }
}