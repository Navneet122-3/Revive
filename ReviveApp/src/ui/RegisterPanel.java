package ui;

import model.Database;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;

public class RegisterPanel extends GradientPanel {
    public RegisterPanel(Consumer<String> navigator) {
        setLayout(new GridBagLayout());
        RoundedPanel card = new RoundedPanel(new GridBagLayout(), 14);
        card.setBackground(new Color(255, 255, 255, 230));
        card.setPreferredSize(new Dimension(480, 380));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 10, 6, 10);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        JLabel title = new JLabel("Register a new account");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        card.add(title, c);

        c.gridwidth = 1; c.gridy++;
        card.add(new JLabel("Name:"), c);
        c.gridx = 1;
        JTextField nameField = new JTextField(20);
        card.add(nameField, c);

        c.gridx = 0; c.gridy++;
        card.add(new JLabel("Contact (username):"), c);
        c.gridx = 1;
        JTextField contactField = new JTextField(20);
        card.add(contactField, c);

        c.gridx = 0; c.gridy++;
        card.add(new JLabel("Role:"), c);
        c.gridx = 1;
        JComboBox<String> role = new JComboBox<>(new String[]{"NGO", "Government Officer", "Local Volunteer"});
        card.add(role, c);

        c.gridx = 0; c.gridy++;
        card.add(new JLabel("Password:"), c);
        c.gridx = 1;
        JPasswordField passField = new JPasswordField(20);
        card.add(passField, c);

        c.gridy++; c.gridx = 0;
        JButton create = new JButton("Create Account");
        create.addActionListener((ActionEvent e) -> {
            // Reset field highlights
            contactField.setBorder(UIManager.getLookAndFeel().getDefaults().getBorder("TextField.border"));

            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            String contact = contactField.getText() == null ? "" : contactField.getText().trim();
            String pw = new String(passField.getPassword());
            String selectedRole = (String) role.getSelectedItem();

            if (contact.isEmpty()) {
                contactField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                JOptionPane.showMessageDialog(this, "Contact (username) is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok = Database.registerUser(name, contact, selectedRole, pw);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Account created. Please login.");
                navigator.accept("login");
            } else {
                contactField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                JOptionPane.showMessageDialog(this, "Contact already exists or invalid details.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        card.add(create, c);

        c.gridx = 1;
        JButton back = new JButton("Back to Login");
        back.addActionListener(e -> navigator.accept("login"));
        card.add(back, c);

        add(card);
    }
}
