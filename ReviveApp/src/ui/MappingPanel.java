package ui;

import model.Database;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;

public class MappingPanel extends GradientPanel {
    public MappingPanel(Consumer<String> navigator) {
        setLayout(new BorderLayout(10,10));
        JPanel left = new RoundedPanel(new BorderLayout(), 12);
        left.setBackground(new Color(255,255,255,230));
        left.setPreferredSize(new Dimension(360, getHeight()));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,8,6,8);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;
        form.add(new JLabel("Village Name:"), c);
        c.gridx = 1;
        JTextField name = new JTextField(18);
        form.add(name, c);

        c.gridx = 0; c.gridy++;
        form.add(new JLabel("State:"), c);
        c.gridx = 1;
        JTextField state = new JTextField(18);
        form.add(state, c);

        c.gridx = 0; c.gridy++;
        form.add(new JLabel("District:"), c);
        c.gridx = 1;
        JTextField district = new JTextField(18);
        form.add(district, c);

        c.gridx = 0; c.gridy++;
        form.add(new JLabel("GPS (lat,long):"), c);
        c.gridx = 1;
        JTextField gps = new JTextField(18);
        form.add(gps, c);

        c.gridx = 0; c.gridy++;
        form.add(new JLabel("Revival Potential:"), c);
        c.gridx = 1;
        JComboBox<String> potential = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        form.add(potential, c);

        c.gridx = 0; c.gridy++;
        form.add(new JLabel("Resources / Notes:"), c);
        c.gridx = 1;
        JTextArea notes = new JTextArea(6,18);
        form.add(new JScrollPane(notes), c);

        c.gridx = 0; c.gridy++;
        JButton upload = new JButton("Upload Data");
        upload.addActionListener((ActionEvent e) -> {
            String villageName = name.getText().trim();
            String villageState = state.getText().trim();
            String villageDistrict = district.getText().trim();
            String gpsCoords = gps.getText().trim();
            String resourcesNotes = notes.getText().trim();
            String revivalPotential = (String) potential.getSelectedItem();
            
            if (villageName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a village name.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int villageId = Database.insertVillage(villageName, villageState, villageDistrict, 
                    gpsCoords, resourcesNotes, revivalPotential);
            
            if (villageId > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Village data saved successfully!\nVillage ID: " + villageId, 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                // Clear form
                name.setText("");
                state.setText("");
                district.setText("");
                gps.setText("");
                notes.setText("");
                potential.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to save village data. Please try again.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        form.add(upload, c);

        left.add(form, BorderLayout.NORTH);

        add(left, BorderLayout.WEST);

        // Mock map placeholder
        JPanel mapPanel = new RoundedPanel(new BorderLayout(), 12);
        mapPanel.setBackground(new Color(255,255,255,200));
        JLabel mock = new JLabel("[Map / Satellite Image Placeholder]", SwingConstants.CENTER);
        mock.setFont(mock.getFont().deriveFont(Font.ITALIC, 16f));
        mapPanel.add(mock, BorderLayout.CENTER);
        add(mapPanel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        JButton back = new JButton("Back");
        back.addActionListener(e -> navigator.accept("dashboard"));
        bottom.add(back);
        add(bottom, BorderLayout.SOUTH);
    }
}
