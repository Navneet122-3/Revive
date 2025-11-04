package ui;

import model.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;

public class LoginPanel extends GradientPanel {
    public LoginPanel(Consumer<String> navigator) {
        setLayout(new GridBagLayout());
        RoundedPanel card = new RoundedPanel(new GridBagLayout(), 14);
        card.setBackground(new Color(255, 255, 255, 220));
        card.setPreferredSize(new Dimension(420, 300));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 12, 8, 12);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        JLabel title = new JLabel("Login to Revive");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        card.add(title, c);

        c.gridwidth = 1; c.gridy++;
        card.add(new JLabel("Username / Contact:"), c);
        c.gridx = 1;
        JTextField userField = new JTextField(18);
        card.add(userField, c);

        c.gridx = 0; c.gridy++;
        card.add(new JLabel("Password:"), c);
        c.gridx = 1;
        JPasswordField passField = new JPasswordField(18);
        card.add(passField, c);

        c.gridy++; c.gridx = 0;
        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener((ActionEvent e) -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            boolean ok = Database.authUser(user, pass);
            if (ok) {
                Database.setCurrentUser(user);
                navigator.accept("dashboard");
            } else JOptionPane.showMessageDialog(this, "Login failed", "Error", JOptionPane.ERROR_MESSAGE);
        });
        card.add(loginBtn, c);

        c.gridx = 1;
        JButton regBtn = new JButton("Register");
        regBtn.addActionListener(e -> navigator.accept("register"));
        card.add(regBtn, c);

        add(card);
    }
}
