import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class HistoryPanel {
    private JPanel panel;
    private MainFrame mainFrame;
    private String userType;

    public HistoryPanel(MainFrame mainFrame, String userType) {
        this.mainFrame = mainFrame;
        this.userType = userType;
        createPanel();
    }
//panel based on user
    private void createPanel() {
        panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(mainFrame.getSecondaryColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String titleText = "Admin".equals(userType) ? "All Booking History - Admin View" : "My Booking History";
        JLabel title = new JLabel(titleText, JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        panel.add(title, BorderLayout.NORTH);

        JTable historyTable = createHistoryTable();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton refreshButton = new JButton("Refresh History");
        refreshButton.setBackground(mainFrame.getPrimaryColor());
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> refreshHistoryTable(historyTable));
        buttonPanel.add(refreshButton);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);
    }

    private JTable createHistoryTable() {
        String[] columns;
        if ("Admin".equals(userType)) {
            columns = new String[]{"Booking ID", "Username", "Slot ID", "Number Plate", "Start Time", "Date", "Duration", "Vehicle Type", "Amount", "Status"};
        } else {
            columns = new String[]{"Booking ID", "Slot ID", "Number Plate", "Start Time", "Date", "Duration", "Vehicle Type", "Amount", "Status"};
        }

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        loadHistoryDataFromDB(model);
        return table;
    }

    private void loadHistoryDataFromDB(DefaultTableModel model) {
        model.setRowCount(0);
        List<Object[]> bookings = DatabaseUtil.getBookings(mainFrame.getCurrentUserName(), "Admin".equals(userType));

        if (bookings.isEmpty()) {
            String message = "Admin".equals(userType) ? "No booking history found in the system." : "No booking history found for user: " + mainFrame.getCurrentUserName();
            JOptionPane.showMessageDialog(mainFrame, message, "No History", JOptionPane.INFORMATION_MESSAGE);
        } else {
            for (Object[] booking : bookings) {
                if ("Admin".equals(userType)) {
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
                } else {
                    model.addRow(new Object[]{
                            booking[0], // booking_id
                            booking[1], // slot_id
                            booking[2], // number_plate
                            booking[3], // start_time
                            booking[4], // booking_date
                            String.format("%.1f hours", booking[5]), // duration_hours
                            booking[6], // vehicle_type
                            String.format("R %.2f", booking[7]), // amount
                            booking[8]  // status
                    });
                }
            }

            String logMessage = "Admin".equals(userType) ?
                    "Admin history loaded: " + bookings.size() + " records" :
                    "User history loaded for " + mainFrame.getCurrentUserName() + ": " + bookings.size() + " records";
            System.out.println(logMessage);
        }
    }

    private void refreshHistoryTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadHistoryDataFromDB(model);

        String message = "Admin".equals(userType) ?
                "All booking history refreshed!\nLoaded " + model.getRowCount() + " records." :
                "Your booking history refreshed!\nLoaded " + model.getRowCount() + " records.";

        JOptionPane.showMessageDialog(mainFrame, message, "Refresh Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    public JPanel getPanel() {
        return panel;
    }
}
