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

public class RegisterPanel {
    private JPanel panel;
    private MainFrame mainFrame;

    public RegisterPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        createPanel();
    }

    private void createPanel() {
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(1200, 700));

        ImagePanel backgroundPanel = new ImagePanel("https://i.ibb.co/L5hY522/parking-lot.jpg", true);
        backgroundPanel.setBounds(0, 0, 1200, 700);
        layeredPane.add(backgroundPanel, JLayeredPane.DEFAULT_LAYER);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBounds(0, 0, 1200, 700);
        layeredPane.add(contentPanel, JLayeredPane.PALETTE_LAYER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel registerBox = new JPanel(new GridBagLayout());
        registerBox.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        registerBox.setBackground(new Color(255, 255, 255, 200));

        JLabel title = new JLabel("Register New User", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(mainFrame.getPrimaryColor());

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        registerBox.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        registerBox.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        registerBox.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        registerBox.add(new JLabel("Full Name:"), gbc);

        gbc.gridx = 1;
        JTextField fullNameField = new JTextField(15);
        registerBox.add(fullNameField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        registerBox.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        JTextField emailField = new JTextField(15);
        registerBox.add(emailField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        registerBox.add(new JLabel("Role:"), gbc);

        gbc.gridx = 1;
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"User", "Admin"});
        registerBox.add(roleCombo, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        registerBox.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        registerBox.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.gridx = 0;
        registerBox.add(new JLabel("Confirm Password:"), gbc);

        gbc.gridx = 1;
        JPasswordField confirmPasswordField = new JPasswordField(15);
        registerBox.add(confirmPasswordField, gbc);

        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JButton confirmRegisterBtn = new JButton("Confirm Register");
        JButton cancelBtn = new JButton("Cancel");

        confirmRegisterBtn.setBackground(mainFrame.getPrimaryColor());
        confirmRegisterBtn.setForeground(Color.WHITE);
        confirmRegisterBtn.setFocusPainted(false);

        cancelBtn.setBackground(new Color(150, 150, 150));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);

        buttonPanel.add(confirmRegisterBtn);
        buttonPanel.add(cancelBtn);
        registerBox.add(buttonPanel, gbc);

        contentPanel.add(registerBox);

        // Action listeners
        confirmRegisterBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String role = (String) roleCombo.getSelectedItem();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (!username.isEmpty() && !fullName.isEmpty() && !email.isEmpty() && !password.isEmpty()) {
                if (!password.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Passwords do not match.",
                            "Registration Error",
                            JOptionPane.ERROR_MESSAGE);
                    passwordField.setText("");
                    confirmPasswordField.setText("");
                    passwordField.requestFocus();
                } else if (password.length() < 6) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Password must be at least 6 characters long.",
                            "Registration Error",
                            JOptionPane.ERROR_MESSAGE);
                } else if (!isValidEmail(email)) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Please enter a valid email address.",
                            "Registration Error",
                            JOptionPane.ERROR_MESSAGE);
                } else {
                    // Show loading message
                    confirmRegisterBtn.setText("Registering...");
                    confirmRegisterBtn.setEnabled(false);

                    // Perform registration in a separate thread
                    new Thread(() -> {
                        boolean registrationSuccess = DatabaseUtil.registerUser(username, fullName, email, role, password);

                        SwingUtilities.invokeLater(() -> {
                            if (registrationSuccess) {
                                JOptionPane.showMessageDialog(mainFrame,
                                        "Registration successful for user: " + username + "\nYou can now log in.",
                                        "Success",
                                        JOptionPane.INFORMATION_MESSAGE);
                                clearRegistrationForm(usernameField, fullNameField, emailField, passwordField, confirmPasswordField);
                                mainFrame.getMainCardLayout().show(mainFrame.getMainPanel(), "Login");
                            } else {
                                JOptionPane.showMessageDialog(mainFrame,
                                        "Registration failed. Username might already exist.",
                                        "Registration Error",
                                        JOptionPane.ERROR_MESSAGE);
                            }

                            // Reset button
                            confirmRegisterBtn.setText("Confirm Register");
                            confirmRegisterBtn.setEnabled(true);
                        });
                    }).start();
                }
            } else {
                JOptionPane.showMessageDialog(mainFrame,
                        "Please fill in all required fields.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> {
            clearRegistrationForm(usernameField, fullNameField, emailField, passwordField, confirmPasswordField);
            mainFrame.getMainCardLayout().show(mainFrame.getMainPanel(), "Login");
        });

        // Enter key support for registration
        passwordField.addActionListener(e -> confirmPasswordField.requestFocus());
        confirmPasswordField.addActionListener(e -> confirmRegisterBtn.doClick());

        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.add(layeredPane, BorderLayout.CENTER);
        this.panel = outerPanel;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private void clearRegistrationForm(JTextField usernameField, JTextField fullNameField, JTextField emailField,
                                       JPasswordField passwordField, JPasswordField confirmPasswordField) {
        usernameField.setText("");
        fullNameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }

    public JPanel getPanel() {
        return panel;
    }
}