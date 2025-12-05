import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class UsersPanel {
    private JPanel panel;
    private MainFrame mainFrame;
    private String userType;

    public UsersPanel(MainFrame mainFrame, String userType) {
        this.mainFrame = mainFrame;
        this.userType = userType;
        createPanel();
    }

    private void createPanel() {
        panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(mainFrame.getSecondaryColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        if ("Admin".equals(userType)) {
            createAdminUsersPanel();
        } else {
            createUserProfilePanel();
        }
    }

    private void createAdminUsersPanel() {
        JLabel title = new JLabel("User Management", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Username", "Full Name", "Email", "Role", "Registration Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        loadAllUsersFromDB(model);

        JTable userTable = new JTable(model);
        userTable.setRowHeight(30);
        userTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);
    }

    private void loadAllUsersFromDB(DefaultTableModel model) {
        String url = "jdbc:mysql://localhost:3306/class2";
        String user = "root";
        String password = "Lancelot@28m";
        String query = "SELECT username, full_name, email, role, registration_date FROM users ORDER BY username";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String regDate = rs.getString("registration_date");
                if (regDate != null && regDate.length() > 16) {
                    regDate = regDate.substring(0, 16);
                }

                model.addRow(new Object[]{
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        regDate
                });
            }
        } catch (SQLException e) {
            System.out.println("Database error loading users: " + e.getMessage());
            JOptionPane.showMessageDialog(mainFrame, "Error loading users: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createUserProfilePanel() {
        JPanel userProfilePanel = new JPanel(new GridBagLayout());
        userProfilePanel.setBackground(mainFrame.getSecondaryColor());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("User Profile", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        userProfilePanel.add(title, gbc);

        // Load user data from database
        String[] userData = loadCurrentUserData();

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        userProfilePanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        JLabel usernameLabel = new JLabel(userData[0]);
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userProfilePanel.add(usernameLabel, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        userProfilePanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        JLabel fullNameLabel = new JLabel(userData[1]);
        fullNameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userProfilePanel.add(fullNameLabel, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        userProfilePanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        JLabel emailLabel = new JLabel(userData[2]);
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userProfilePanel.add(emailLabel, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        userProfilePanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        JLabel roleLabel = new JLabel(userData[3]);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        roleLabel.setForeground(mainFrame.getPrimaryColor());
        userProfilePanel.add(roleLabel, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("This is your profile information. Contact admin to update details.", JLabel.CENTER);
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        infoLabel.setForeground(Color.GRAY);
        userProfilePanel.add(infoLabel, gbc);

        panel.add(userProfilePanel, BorderLayout.CENTER);
    }

    private String[] loadCurrentUserData() {
        String url = "jdbc:mysql://localhost:3306/class2";
        String dbUser = "root";
        String dbPassword = "Lancelot@28m";
        String query = "SELECT username, full_name, email, role FROM users WHERE username = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, mainFrame.getCurrentUserName());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new String[]{
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("role")
                };
            } else {
                return new String[]{mainFrame.getCurrentUserName(), "Not available", "Not available", mainFrame.getCurrentUserType()};
            }
        } catch (SQLException e) {
            System.out.println("Database error loading user data: " + e.getMessage());
            return new String[]{mainFrame.getCurrentUserName(), "Not available", "Not available", mainFrame.getCurrentUserType()};
        }
    }

    public JPanel getPanel() {
        return panel;
    }
}
