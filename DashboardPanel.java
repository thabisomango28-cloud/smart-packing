import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;

public class DashboardPanel {
    private JPanel panel;
    private MainFrame mainFrame;
    private CardLayout contentCardLayout;
    private JPanel contentPanel;
    private JLabel titleLabel;

    public DashboardPanel(MainFrame mainFrame, String userType) {
        this.mainFrame = mainFrame;
        createPanel(userType);
    }

    private void createPanel(String userType) {
        this.panel = new JPanel(new BorderLayout(0, 0));
        this.panel.setBackground(mainFrame.getSecondaryColor());

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(mainFrame.getPrimaryColor());
        headerPanel.setPreferredSize(new Dimension(mainFrame.getWidth(), 60));

        this.titleLabel = new JLabel("Smart Parking System", JLabel.CENTER);
        this.titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        this.titleLabel.setForeground(Color.WHITE);
        headerPanel.add(this.titleLabel, BorderLayout.CENTER);

        JLabel userLabel = new JLabel("Logged in as: " + mainFrame.getCurrentUserName() + " (" + userType + ")", JLabel.RIGHT);
        userLabel.setForeground(Color.WHITE);
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        headerPanel.add(userLabel, BorderLayout.EAST);

        this.panel.add(headerPanel, BorderLayout.NORTH);

        // Split Pane for Menu and Content
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(200);
        splitPane.setDividerSize(3);

        JPanel menuPanel = createMenuPanel(userType);
        splitPane.setLeftComponent(menuPanel);

        this.contentCardLayout = new CardLayout();
        this.contentPanel = new JPanel(this.contentCardLayout);
        this.contentPanel.setBackground(mainFrame.getSecondaryColor());

        // Create content panels based on user type
        createContentPanels(userType);

        splitPane.setRightComponent(this.contentPanel);
        this.panel.add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createMenuPanel(String userType) {
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(mainFrame.getPrimaryColor());
        menuPanel.setPreferredSize(new Dimension(200, mainFrame.getHeight()));

        // Create menu buttons
        JButton slotsBtn = createMenuButton("Parking Slots", "P");
        JButton bookingBtn = createMenuButton("Booking", "B");
        JButton paymentBtn = createMenuButton("Payments", "$");
        JButton historyBtn = createMenuButton("History", "H");
        JButton usersBtn = createMenuButton("Users", "U");
        JButton reportsBtn = createMenuButton("Reports", "R");
        JButton logoutBtn = createMenuButton("Logout", "X");
        logoutBtn.setBackground(mainFrame.getErrorColor());

        menuPanel.add(Box.createVerticalStrut(20));

        if ("Admin".equals(userType)) {
            menuPanel.add(slotsBtn);
            menuPanel.add(bookingBtn);
            menuPanel.add(paymentBtn);
            menuPanel.add(historyBtn);
            menuPanel.add(usersBtn);
            menuPanel.add(reportsBtn);
        } else if ("User".equals(userType)) {
            menuPanel.add(slotsBtn);
            menuPanel.add(bookingBtn);
            menuPanel.add(paymentBtn);
            menuPanel.add(historyBtn);
            menuPanel.add(usersBtn);
            menuPanel.add(reportsBtn);
        }

        menuPanel.add(Box.createVerticalGlue());
        menuPanel.add(logoutBtn);
        menuPanel.add(Box.createVerticalStrut(10));

        return menuPanel;
    }

    private JButton createMenuButton(final String text, String icon) {
        final Color buttonNormal = new Color(70, 130, 180);
        final Color buttonHover = new Color(100, 149, 237);
        final Color logoutNormal = new Color(205, 92, 92);
        final Color logoutHover = new Color(220, 110, 110);

        String displayText = " [" + icon + "]  " + text;

        final JButton button = new JButton(displayText);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setMaximumSize(new Dimension(200, 50));
        button.setPreferredSize(new Dimension(200, 50));

        if ("Logout".equals(text)) {
            button.setBackground(logoutNormal);
        } else {
            button.setBackground(buttonNormal);
        }

        // Add hover effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if ("Logout".equals(text)) {
                    button.setBackground(logoutHover);
                } else {
                    button.setBackground(buttonHover);
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if ("Logout".equals(text)) {
                    button.setBackground(logoutNormal);
                } else {
                    button.setBackground(buttonNormal);
                }
            }
        });

        // Add action listener
        button.addActionListener(e -> {
            if ("Logout".equals(text)) {
                mainFrame.setCurrentUserName("Guest");
                mainFrame.setCurrentUserType(null);
                mainFrame.getMainCardLayout().show(mainFrame.getMainPanel(), "Login");
            } else {
                contentCardLayout.show(contentPanel, text);
                titleLabel.setText("Smart Parking System - " + text);
            }
        });

        return button;
    }

    private void createContentPanels(String userType) {
        // Add all content panels to the card layout
        contentPanel.add(new ParkingSlotsPanel(mainFrame, userType).getPanel(), "Parking Slots");
        contentPanel.add(new BookingPanel(mainFrame, userType).getPanel(), "Booking");
        contentPanel.add(new PaymentsPanel(mainFrame, userType).getPanel(), "Payments");
        contentPanel.add(new HistoryPanel(mainFrame, userType).getPanel(), "History");
        contentPanel.add(new UsersPanel(mainFrame, userType).getPanel(), "Users");
        contentPanel.add(new ReportsPanel(mainFrame, userType).getPanel(), "Reports");

        // Show the default panel
        contentCardLayout.show(contentPanel, "Parking Slots");
        titleLabel.setText("Smart Parking System - Parking Slots");
    }

    // Add this method to allow programmatic navigation to Payments panel
    public void showPaymentsPanel() {
        contentCardLayout.show(contentPanel, "Payments");
        titleLabel.setText("Smart Parking System - Payments");
    }

    public JPanel getPanel() {
        return panel;
    }
}