import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class LoginPanel {
    private JPanel panel;
    private MainFrame mainFrame;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        createPanel();
    }

    private void createPanel() {
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(1200, 700));
// code for background image
        ImagePanel backgroundPanel = new ImagePanel("https://i.ibb.co/L5hY522/parking-lot.jpg", true);
        backgroundPanel.setBounds(0, 0, 1200, 700);
        layeredPane.add(backgroundPanel, JLayeredPane.DEFAULT_LAYER);

        JPanel loginContentPanel = new JPanel(new GridBagLayout());
        loginContentPanel.setOpaque(false);
        loginContentPanel.setBounds(0, 0, 1200, 700);
        layeredPane.add(loginContentPanel, JLayeredPane.PALETTE_LAYER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel loginBox = new JPanel(new GridBagLayout());
        loginBox.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        loginBox.setBackground(new Color(255, 255, 255, 200));

        JLabel title = new JLabel("Smart Parking System", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        loginBox.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        loginBox.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        loginBox.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        loginBox.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        loginBox.add(passwordField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        loginBox.add(new JLabel("User Type:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> userTypeCombo = new JComboBox<>(new String[]{"Admin", "User"});
        loginBox.add(userTypeCombo, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        loginBtn.setBackground(mainFrame.getPrimaryColor());
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);

        registerBtn.setBackground(new Color(50, 50, 50));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);

        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);
        loginBox.add(buttonPanel, gbc);

        loginContentPanel.add(loginBox);


        // Action listeners
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String selectedUserType = (String) userTypeCombo.getSelectedItem();

            if (!username.isEmpty() && !password.isEmpty()) {
                // Show loading message
                loginBtn.setText("Logging in...");
                loginBtn.setEnabled(false);

                // Perform authentication in a separate thread to avoid UI freeze
                new Thread(() -> {
                    try {
                        User authenticatedUser = DatabaseUtil.authenticateUser(username, password, selectedUserType);

                        SwingUtilities.invokeLater(() -> {
                            if (authenticatedUser != null) {
                                mainFrame.setCurrentUserType(authenticatedUser.getRole());
                                mainFrame.setCurrentUserName(authenticatedUser.getUsername());
                                usernameField.setText("");
                                passwordField.setText("");

                                // Initialize sample data for new users


                                mainFrame.createMainDashboard(mainFrame.getCurrentUserType());
                                mainFrame.getMainCardLayout().show(mainFrame.getMainPanel(), "Dashboard");
                                JOptionPane.showMessageDialog(mainFrame,
                                        "Login successful! Welcome " + authenticatedUser.getFullName(),
                                        "Success",
                                        JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(mainFrame,
                                        "Invalid username, password, or user type. Please try again.",
                                        "Login Failed",
                                        JOptionPane.ERROR_MESSAGE);
                                passwordField.setText("");
                                passwordField.requestFocus();
                            }

                            // Reset login button
                            loginBtn.setText("Login");
                            loginBtn.setEnabled(true);
                        });
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(mainFrame,
                                    "An error occurred during login: " + ex.getMessage(),
                                    "Login Error",
                                    JOptionPane.ERROR_MESSAGE);
                            loginBtn.setText("Login");
                            loginBtn.setEnabled(true);
                        });
                    }
                }).start();
            } else {
                JOptionPane.showMessageDialog(mainFrame,
                        "Please enter username and password.",
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        registerBtn.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
            mainFrame.getMainCardLayout().show(mainFrame.getMainPanel(), "Register");
        });

        // Enter key support for login
        passwordField.addActionListener(e -> loginBtn.doClick());
        usernameField.addActionListener(e -> passwordField.requestFocus());

        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.add(layeredPane, BorderLayout.CENTER);
        this.panel = outerPanel;
    }



    public JPanel getPanel() {
        return panel;
    }
}
