package ui;

import model.Database;
import javax.swing.*;
import java.awt.*;

/**
 * Main application window. Uses CardLayout to switch between screens:
 * login, register, dashboard, mapping, forum.
 */
public class MainWindow extends JFrame {
    private CardLayout cards = new CardLayout();
    private JPanel cardPanel = new JPanel(cards);
    private DashboardPanel dashboard;
    private ForumPanel forum;

    public MainWindow() {
        super("ReviveApp - Ghost Village Mapping Prototype");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Ensure a consistent font - prefer Segoe UI on Windows, fallback to Times New Roman
        Font appFont = getPreferredFont();
        UIManager.put("Label.font", appFont);
        UIManager.put("Button.font", appFont);
        UIManager.put("TextField.font", appFont);
        UIManager.put("TextArea.font", appFont);
        UIManager.put("ComboBox.font", appFont);

        // Create panels (instantiate all up-front — no lazy loading)
        LoginPanel login = new LoginPanel(this::showCard);
        RegisterPanel register = new RegisterPanel(this::showCard);
        dashboard = new DashboardPanel(this::showCard);
        MappingPanel mapping = new MappingPanel(this::showCard);
        forum = new ForumPanel();

        cardPanel.add(login, "login");
        cardPanel.add(register, "register");
        cardPanel.add(dashboard, "dashboard");
        cardPanel.add(mapping, "mapping");
        cardPanel.add(forum, "forum");

        // Side navigation
        RoundedPanel side = new RoundedPanel(new GridBagLayout(), 12);
        side.setBackground(new Color(255, 255, 255, 220));
        side.setPreferredSize(new Dimension(200, getHeight()));
        GridBagConstraints sc = new GridBagConstraints();
        sc.insets = new Insets(8, 8, 8, 8);
        sc.gridx = 0; sc.gridy = 0; sc.fill = GridBagConstraints.HORIZONTAL;

        JLabel navTitle = new JLabel("Navigate");
        navTitle.setFont(navTitle.getFont().deriveFont(Font.BOLD, 16f));
        side.add(navTitle, sc);

        sc.gridy++;
        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> showCard("login"));
        side.add(btnLogin, sc);

        sc.gridy++;
        JButton btnRegister = new JButton("Register");
        btnRegister.addActionListener(e -> showCard("register"));
        side.add(btnRegister, sc);

        sc.gridy++;
        JButton btnDashboard = new JButton("Dashboard");
        btnDashboard.addActionListener(e -> {
            showCard("dashboard");
            // Refresh dashboard data when navigating to it
            if (dashboard != null) {
                dashboard.refreshTable();
            }
        });
        side.add(btnDashboard, sc);

        sc.gridy++;
        JButton btnMapping = new JButton("Mapping");
        btnMapping.addActionListener(e -> showCard("mapping"));
        side.add(btnMapping, sc);

        sc.gridy++;
        JButton btnForum = new JButton("Forum");
        btnForum.addActionListener(e -> {
            showCard("forum");
            // Refresh forum posts when navigating to it
            if (forum != null) {
                forum.loadForumPosts();
            }
        });
        side.add(btnForum, sc);

        // Layout: side nav left + cards center
        JPanel main = new JPanel(new BorderLayout());
        main.add(side, BorderLayout.WEST);
        main.add(cardPanel, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);

        // start at login
        showCard("login");
    }

    private Font getPreferredFont() {
        String preferred = System.getProperty("os.name").toLowerCase().contains("win") ? "Segoe UI" : "Times New Roman";
        Font f = new Font(preferred, Font.PLAIN, 14);
        if (f.getFamily().equalsIgnoreCase("dialog")) {
            // fallback
            f = new Font("Times New Roman", Font.PLAIN, 14);
        }
        return f;
    }

    public void showCard(String name) {
        cards.show(cardPanel, name);
    }
}
