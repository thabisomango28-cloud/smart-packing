import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class ReportsPanel {
    private JPanel panel;
    private MainFrame mainFrame;
    private String userType;

    public ReportsPanel(MainFrame mainFrame, String userType) {
        this.mainFrame = mainFrame;
        this.userType = userType;
        createPanel();
    }

    private void createPanel() {
        panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(mainFrame.getSecondaryColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("System Reports", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        panel.add(title, BorderLayout.NORTH);

        if ("Admin".equals(userType)) {
            createAdminReports();
        } else {
            createUserReports();
        }
    }

    private void createAdminReports() {
        JTextArea reportArea = new JTextArea(generateAdminReport());
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
    }

    private void createUserReports() {
        JTextArea reportArea = new JTextArea(generateUserReport());
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
    }

    private String generateAdminReport() {
        StringBuilder report = new StringBuilder();
        report.append("ADMIN SYSTEM REPORT\n");
        report.append("===================\n\n");

        try (Connection conn = DatabaseUtil.getConnection()) {
            // Total Revenue
            String revenueQuery = "SELECT SUM(amount) as total_revenue FROM bookings WHERE status = 'Paid' OR status = 'Completed'";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(revenueQuery)) {
                if (rs.next()) {
                    double revenue = rs.getDouble("total_revenue");
                    report.append(String.format("Total Revenue: R %.2f\n", revenue));
                }
            }

            // Parking Slots Statistics
            String slotsQuery = "SELECT COUNT(*) as total_slots, SUM(CASE WHEN status = 'Occupied' THEN 1 ELSE 0 END) as occupied_slots FROM slots";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(slotsQuery)) {
                if (rs.next()) {
                    int totalSlots = rs.getInt("total_slots");
                    int occupiedSlots = rs.getInt("occupied_slots");
                    double occupancyRate = totalSlots > 0 ? (double) occupiedSlots * 100.0 / totalSlots : 0.0;
                    report.append(String.format("Total Slots: %d\n", totalSlots));
                    report.append(String.format("Occupied Slots: %d\n", occupiedSlots));
                    report.append(String.format("Occupancy Rate: %.1f%%\n", occupancyRate));
                }
            }

            // User Statistics
            String usersQuery = "SELECT COUNT(*) as total_users FROM users";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(usersQuery)) {
                if (rs.next()) {
                    int totalUsers = rs.getInt("total_users");
                    report.append(String.format("Total Registered Users: %d\n", totalUsers));
                }
            }

            // Top User
            String topUserQuery = "SELECT username, COUNT(*) as booking_count FROM bookings GROUP BY username ORDER BY booking_count DESC LIMIT 1";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(topUserQuery)) {
                if (rs.next()) {
                    String topUser = rs.getString("username");
                    int bookingCount = rs.getInt("booking_count");
                    report.append(String.format("Top User: %s (%d bookings)\n", topUser, bookingCount));
                }
            }

            // Recent Bookings
            String recentBookingsQuery = "SELECT COUNT(*) as recent_bookings FROM bookings WHERE booking_date >= CURDATE() - INTERVAL 7 DAY";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(recentBookingsQuery)) {
                if (rs.next()) {
                    int recentBookings = rs.getInt("recent_bookings");
                    report.append(String.format("Bookings (Last 7 days): %d\n", recentBookings));
                }
            }

        } catch (SQLException e) {
            report.append("Error generating admin report. Please try again.\n");
            report.append("Error: ").append(e.getMessage()).append("\n");
            System.out.println("Database error generating admin report: " + e.getMessage());
        }

        report.append("\n--- Report Generated on ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date())).append(" ---");
        return report.toString();
    }

    private String generateUserReport() {
        StringBuilder report = new StringBuilder();
        report.append("MY PARKING USAGE REPORT\n");
        report.append("=======================\n\n");

        try (Connection conn = DatabaseUtil.getConnection()) {
            String username = mainFrame.getCurrentUserName();

            // User booking statistics
            String bookingQuery = "SELECT COUNT(*) as total_bookings, COALESCE(SUM(duration_hours), 0) as total_hours, COALESCE(SUM(amount), 0) as total_paid FROM bookings WHERE username = ? AND (status = 'Paid' OR status = 'Completed')";
            try (PreparedStatement pstmt = conn.prepareStatement(bookingQuery)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    int totalBookings = rs.getInt("total_bookings");
                    double totalHours = rs.getDouble("total_hours");
                    double totalPaid = rs.getDouble("total_paid");

                    report.append(String.format("Total Bookings: %d\n", totalBookings));
                    report.append(String.format("Total Time Parked: %.1f Hours\n", totalHours));
                    report.append(String.format("Total Amount Paid: R %.2f\n", totalPaid));
                    report.append("\n");
                }
            }

            // Most used vehicle type
            String vehicleQuery = "SELECT vehicle_type, COUNT(*) as count FROM bookings WHERE username = ? GROUP BY vehicle_type ORDER BY count DESC LIMIT 1";
            try (PreparedStatement pstmt = conn.prepareStatement(vehicleQuery)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    String favVehicle = rs.getString("vehicle_type");
                    int favCount = rs.getInt("count");
                    report.append(String.format("Most Used Vehicle: %s (%d bookings)\n", favVehicle, favCount));
                }
            }

            // Recent activity
            String recentQuery = "SELECT slot_id, booking_date, duration_hours, amount FROM bookings WHERE username = ? ORDER BY booking_timestamp DESC LIMIT 3";
            try (PreparedStatement pstmt = conn.prepareStatement(recentQuery)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();

                report.append("\nRecent Activity:\n");
                while (rs.next()) {
                    report.append(String.format("- %s: Slot %s, %.1f hours, R %.2f\n",
                            rs.getString("booking_date"),
                            rs.getString("slot_id"),
                            rs.getDouble("duration_hours"),
                            rs.getDouble("amount")));
                }
            }

        } catch (SQLException e) {
            report.append("Error generating user report. Please try again.\n");
            report.append("Error: ").append(e.getMessage()).append("\n");
            System.out.println("Database error generating user report: " + e.getMessage());
        }

        report.append("\n--- Report Generated on ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date())).append(" ---");
        return report.toString();
    }

    public JPanel getPanel() {
        return panel;
    }
}
