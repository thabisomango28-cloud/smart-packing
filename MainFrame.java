import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {
    private JPanel mainPanel;
    private JPanel loginPanel;
    private JPanel registerPanel;
    private DashboardPanel dashboardPanel; // Changed from JPanel to DashboardPanel
    private CardLayout mainCardLayout;
    private String currentUserType;
    private String currentUserName = "Guest";

    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color SECONDARY_COLOR = new Color(240, 240, 240);
    private final Color ERROR_COLOR = new Color(204, 0, 0);

    public MainFrame() {
        this.setTitle("Smart Parking System - Group 17");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1200, 700);
        this.setLocationRelativeTo(null);

        this.mainCardLayout = new CardLayout();
        this.mainPanel = new JPanel(this.mainCardLayout);

        this.loginPanel = new LoginPanel(this).getPanel();
        this.registerPanel = new RegisterPanel(this).getPanel();

        this.mainPanel.add(this.loginPanel, "Login");
        this.mainPanel.add(this.registerPanel, "Register");
        this.add(this.mainPanel);

        this.mainCardLayout.show(this.mainPanel, "Login");
        this.setVisible(true);
    }

    // Getters and setters
    public CardLayout getMainCardLayout() { return mainCardLayout; }
    public JPanel getMainPanel() { return mainPanel; }
    public String getCurrentUserType() { return currentUserType; }
    public void setCurrentUserType(String currentUserType) { this.currentUserType = currentUserType; }
    public String getCurrentUserName() { return currentUserName; }
    public void setCurrentUserName(String currentUserName) { this.currentUserName = currentUserName; }
    public Color getPrimaryColor() { return PRIMARY_COLOR; }
    public Color getSecondaryColor() { return SECONDARY_COLOR; }
    public Color getErrorColor() { return ERROR_COLOR; }

    public void createMainDashboard(String userType) {
        this.dashboardPanel = new DashboardPanel(this, userType);
        this.mainPanel.add(this.dashboardPanel.getPanel(), "Dashboard");
        System.out.println("Dashboard panel added to main panel");
    }

    // Add this getter method for DashboardPanel
    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }

    public void showLoginPanel() {
        mainCardLayout.show(mainPanel, "Login");
    }
}

