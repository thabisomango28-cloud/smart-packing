import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class DatabaseUtil {
    private static Connection conn = null;
    private static final String URL = "jdbc:mysql://localhost:3306/class2";
    private static final String USER = "root";
    private static final String PASSWORD = "Lancelot@28m";

    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found: " + e.getMessage());
            throw new SQLException("Database driver not found");
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            throw e;
        }
    }

    // Test database connection
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return true;
        } catch (SQLException e) {
            System.out.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    // User authentication
    public static User authenticateUser(String username, String password, String expectedRole) {
        String query = "SELECT username, full_name, email, role, password FROM users WHERE username = ? AND role = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            pstmt.setString(2, expectedRole);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                System.out.println("User not found or wrong role: " + username + " - " + expectedRole);
                return null;
            }

            String storedPassword = rs.getString("password");
            String fullName = rs.getString("full_name");
            String email = rs.getString("email");
            String actualRole = rs.getString("role");

            if (!password.equals(storedPassword)) {
                System.out.println("Password mismatch for user: " + username);
                return null;
            }

            System.out.println("Login successful for user: " + username);
            return new User(username, fullName, email, actualRole, storedPassword);

        } catch (SQLException e) {
            System.out.println("Database error during authentication: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Database connection error: " + e.getMessage() +
                            "\nPlease check if MySQL server is running.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    // User registration
    public static boolean registerUser(String username, String fullName, String email, String role, String password) {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS users (" +
                "username VARCHAR(50) PRIMARY KEY, " +
                "full_name VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100) NOT NULL, " +
                "role VARCHAR(20) NOT NULL, " +
                "password VARCHAR(100) NOT NULL, " +
                "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String insertUserSQL = "INSERT INTO users (username, full_name, email, role, password) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection()) {
            // Create users table if it doesn't exist
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
                System.out.println("Users table ensured to exist");
            }

            // Check if username already exists
            if (isUsernameExists(conn, username)) {
                JOptionPane.showMessageDialog(null,
                        "Username '" + username + "' already exists. Please choose a different username.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }

            // Check if email already exists
            if (isEmailExists(conn, email)) {
                JOptionPane.showMessageDialog(null,
                        "Email '" + email + "' is already registered. Please use a different email.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }

            // Insert new user
            try (PreparedStatement pstmt = conn.prepareStatement(insertUserSQL)) {
                pstmt.setString(1, username);
                pstmt.setString(2, fullName);
                pstmt.setString(3, email);
                pstmt.setString(4, role);
                pstmt.setString(5, password);
                int rowsAffected = pstmt.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("User registered successfully: " + username);
                    return true;
                } else {
                    System.out.println("Failed to register user: " + username);
                    return false;
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error during registration: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Database error: " + e.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // Parking slots methods
    public static List<Object[]> getParkingSlots() {
        List<Object[]> slots = new ArrayList<>();
        String createTableSQL = "CREATE TABLE IF NOT EXISTS slots (" +
                "idslots VARCHAR(10) PRIMARY KEY, " +
                "status VARCHAR(20), " +
                "vtype VARCHAR(20), " +
                "location VARCHAR(50))";

        String query = "SELECT idslots, status, vtype, location FROM slots ORDER BY idslots";

        try (Connection conn = getConnection()) {
            // Create slots table if it doesn't exist
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
            }

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    String id = rs.getString("idslots");
                    String status = rs.getString("status");
                    String vehicleType = rs.getString("vtype");
                    String location = rs.getString("location");
                    slots.add(new Object[]{id, status, vehicleType, location});
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading parking slots: " + e.getMessage());
        }
        return slots;
    }

    public static boolean addParkingSlot(String slotId, String status, String vehicleType, String location) {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS slots (idslots VARCHAR(10) PRIMARY KEY, status VARCHAR(20), vtype VARCHAR(20), location VARCHAR(50))";
        String insertSQL = "INSERT INTO slots (idslots, status, vtype, location) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection()) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
            }

            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                pstmt.setString(1, slotId);
                pstmt.setString(2, status);
                pstmt.setString(3, vehicleType);
                pstmt.setString(4, location);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error adding parking slot: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateSlotStatus(String slotId, String newStatus) {
        String sql = "UPDATE slots SET status = ? WHERE idslots = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setString(2, slotId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating slot status: " + e.getMessage());
            return false;
        }
    }



    // Booking methods
    public static List<Object[]> getBookings(String username, boolean isAdmin) {
        List<Object[]> bookings = new ArrayList<>();
        String createTableSQL = "CREATE TABLE IF NOT EXISTS bookings (" +
                "booking_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "slot_id VARCHAR(10) NOT NULL, " +
                "username VARCHAR(50) NOT NULL, " +
                "number_plate VARCHAR(20) NOT NULL, " +
                "start_time VARCHAR(10) NOT NULL, " +
                "booking_date VARCHAR(20) NOT NULL, " +
                "duration_hours DOUBLE NOT NULL, " +
                "vehicle_type VARCHAR(20) NOT NULL, " +
                "amount DOUBLE NOT NULL, " +
                "status VARCHAR(20) DEFAULT 'Confirmed', " +
                "booking_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String query;

        if (isAdmin) {
            query = "SELECT booking_id, username, slot_id, number_plate, start_time, booking_date, duration_hours, vehicle_type, amount, status FROM bookings ORDER BY booking_timestamp DESC";
        } else {
            query = "SELECT booking_id, slot_id, number_plate, start_time, booking_date, duration_hours, vehicle_type, amount, status FROM bookings WHERE username = ? ORDER BY booking_timestamp DESC";
        }

        try (Connection conn = getConnection()) {
            // Create bookings table if it doesn't exist
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
            }

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                if (!isAdmin) {
                    pstmt.setString(1, username);
                }

                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    if (isAdmin) {
                        bookings.add(new Object[]{
                                rs.getInt("booking_id"),
                                rs.getString("username"),
                                rs.getString("slot_id"),
                                rs.getString("number_plate"),
                                rs.getString("start_time"),
                                rs.getString("booking_date"),
                                rs.getDouble("duration_hours"),
                                rs.getString("vehicle_type"),
                                rs.getDouble("amount"),
                                rs.getString("status")
                        });
                    } else {
                        bookings.add(new Object[]{
                                rs.getInt("booking_id"),
                                rs.getString("slot_id"),
                                rs.getString("number_plate"),
                                rs.getString("start_time"),
                                rs.getString("booking_date"),
                                rs.getDouble("duration_hours"),
                                rs.getString("vehicle_type"),
                                rs.getDouble("amount"),
                                rs.getString("status")
                        });
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading bookings: " + e.getMessage());
        }
        return bookings;
    }

    public static boolean createBooking(String slotId, String username, String numberPlate, String startTime,
                                        String date, double duration, String vehicleType, double amount) {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS bookings (booking_id INT AUTO_INCREMENT PRIMARY KEY, slot_id VARCHAR(10) NOT NULL, username VARCHAR(50) NOT NULL, number_plate VARCHAR(20) NOT NULL, start_time VARCHAR(10) NOT NULL, booking_date VARCHAR(20) NOT NULL, duration_hours DOUBLE NOT NULL, vehicle_type VARCHAR(20) NOT NULL, amount DOUBLE NOT NULL, status VARCHAR(20) DEFAULT 'Confirmed', booking_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        String insertSQL = "INSERT INTO bookings (slot_id, username, number_plate, start_time, booking_date, duration_hours, vehicle_type, amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String updateSlotSQL = "UPDATE slots SET status = 'Occupied' WHERE idslots = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Create table if not exists
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(createTableSQL);
                }

                // Insert booking
                try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                    pstmt.setString(1, slotId);
                    pstmt.setString(2, username);
                    pstmt.setString(3, numberPlate);
                    pstmt.setString(4, startTime);
                    pstmt.setString(5, date);
                    pstmt.setDouble(6, duration);
                    pstmt.setString(7, vehicleType);
                    pstmt.setDouble(8, amount);
                    pstmt.executeUpdate();
                }

                // Update slot status
                try (PreparedStatement pstmt = conn.prepareStatement(updateSlotSQL)) {
                    pstmt.setString(1, slotId);
                    pstmt.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Error creating booking: " + e.getMessage());
            return false;
        }
    }

    // Payment methods
    public static boolean processPayment(String username, double amount, String paymentMethod, String reference) {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS payments (payment_id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL, amount DOUBLE NOT NULL, payment_method VARCHAR(20) NOT NULL, payment_reference VARCHAR(50) UNIQUE NOT NULL, payment_status VARCHAR(20) DEFAULT 'Completed', payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        String insertSQL = "INSERT INTO payments (username, amount, payment_method, payment_reference) VALUES (?, ?, ?, ?)";
        String updateBookingSQL = "UPDATE bookings SET status = 'Paid' WHERE username = ? AND status = 'Confirmed' ORDER BY booking_timestamp DESC LIMIT 1";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Create table if not exists
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(createTableSQL);
                }

                // Insert payment
                try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                    pstmt.setString(1, username);
                    pstmt.setDouble(2, amount);
                    pstmt.setString(3, paymentMethod);
                    pstmt.setString(4, reference);
                    pstmt.executeUpdate();
                }

                // Update booking status
                try (PreparedStatement pstmt = conn.prepareStatement(updateBookingSQL)) {
                    pstmt.setString(1, username);
                    pstmt.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Error processing payment: " + e.getMessage());
            return false;
        }
    }

    // Get payments for admin or user
    public static List<Object[]> getPayments(boolean isAdmin, String username) {
        List<Object[]> payments = new ArrayList<>();
        String createTableSQL = "CREATE TABLE IF NOT EXISTS payments (payment_id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL, amount DOUBLE NOT NULL, payment_method VARCHAR(20) NOT NULL, payment_reference VARCHAR(50) UNIQUE NOT NULL, payment_status VARCHAR(20) DEFAULT 'Completed', payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String query;

        if (isAdmin) {
            query = "SELECT payment_id, username, amount, payment_method, payment_reference, payment_status, payment_date FROM payments ORDER BY payment_date DESC";
        } else {
            query = "SELECT payment_id, amount, payment_method, payment_reference, payment_status, payment_date FROM payments WHERE username = ? ORDER BY payment_date DESC";
        }

        try (Connection conn = getConnection()) {
            // Create payments table if it doesn't exist
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
            }

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                if (!isAdmin) {
                    pstmt.setString(1, username);
                }

                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    if (isAdmin) {
                        payments.add(new Object[]{
                                rs.getInt("payment_id"),
                                rs.getString("username"),
                                rs.getDouble("amount"),
                                rs.getString("payment_method"),
                                rs.getString("payment_reference"),
                                rs.getString("payment_status"),
                                rs.getString("payment_date")
                        });
                    } else {
                        payments.add(new Object[]{
                                rs.getInt("payment_id"),
                                rs.getDouble("amount"),
                                rs.getString("payment_method"),
                                rs.getString("payment_reference"),
                                rs.getString("payment_status"),
                                rs.getString("payment_date")
                        });
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading payments: " + e.getMessage());
        }
        return payments;
    }

    public static List<String> getAvailableSlots() {
        List<String> slots = new ArrayList<>();
        String query = "SELECT idslots FROM slots WHERE status = 'Available' ORDER BY idslots";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                slots.add(rs.getString("idslots"));
            }
        } catch (SQLException e) {
            System.out.println("Error loading available slots: " + e.getMessage());
        }
        return slots;
    }

    // Helper methods
    private static boolean isUsernameExists(Connection conn, String username) throws SQLException {
        String checkSQL = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(checkSQL)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private static boolean isEmailExists(Connection conn, String email) throws SQLException {
        String checkSQL = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(checkSQL)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    // Initialize database with sample data
    public static void initializeSampleData() {
        try (Connection conn = getConnection()) {
            // Insert sample users if they don't exist
            String insertUsersSQL = "INSERT IGNORE INTO users (username, full_name, email, role, password) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertUsersSQL)) {
                pstmt.setString(1, "admin");
                pstmt.setString(2, "System Administrator");
                pstmt.setString(3, "admin@parking.com");
                pstmt.setString(4, "Admin");
                pstmt.setString(5, "admin123");
                pstmt.addBatch();

                pstmt.setString(1, "user1");
                pstmt.setString(2, "John Doe");
                pstmt.setString(3, "john@example.com");
                pstmt.setString(4, "User");
                pstmt.setString(5, "user123");
                pstmt.addBatch();

                pstmt.executeBatch();
            }

            // Insert sample slots if they don't exist
            String insertSlotsSQL = "INSERT IGNORE INTO slots (idslots, status, vtype, location) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSlotsSQL)) {
                pstmt.setString(1, "1A");
                pstmt.setString(2, "Available");
                pstmt.setString(3, "Car");
                pstmt.setString(4, "Level 1");
                pstmt.addBatch();

                pstmt.setString(1, "2B");
                pstmt.setString(2, "Available");
                pstmt.setString(3, "Motorcycle");
                pstmt.setString(4, "Level 2");
                pstmt.addBatch();

                pstmt.setString(1, "3C");
                pstmt.setString(2, "Occupied");
                pstmt.setString(3, "Car");
                pstmt.setString(4, "Level 3");
                pstmt.addBatch();

                pstmt.setString(1, "4D");
                pstmt.setString(2, "Maintenance");
                pstmt.setString(3, "Truck");
                pstmt.setString(4, "Level 1");
                pstmt.addBatch();

                pstmt.executeBatch();
            }

            System.out.println("Sample data initialized successfully");
        } catch (SQLException e) {
            System.out.println("Error initializing sample data: " + e.getMessage());
        }
    }

    public static void manuallyCheckExpiredBookings() {
        try {
            String sql = "CALL CheckExpiredBookings()";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.execute();
            System.out.println("Manually checked for expired bookings");
        } catch (SQLException e) {
            System.err.println("Error calling CheckExpiredBookings: " + e.getMessage());
        }
    }

    // Call this method when your application starts
    public static void initializeExpirationSystem() {
        manuallyCheckExpiredBookings();
    }

}



