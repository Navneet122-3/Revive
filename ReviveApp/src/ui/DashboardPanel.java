package ui;

import model.Database;
import model.DatabaseHelper;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Vector;
import java.util.function.Consumer;

public class DashboardPanel extends GradientPanel {
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField stateField;
    private JTextField districtField;
    private JComboBox<String> potentialCombo;
    private java.util.Set<Integer> changedIds = new java.util.HashSet<>();
    
    public DashboardPanel(Consumer<String> navigator) {
        setLayout(new BorderLayout(12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Filter by State:"));
        stateField = new JTextField(12);
        top.add(stateField);
        top.add(new JLabel("District:"));
        districtField = new JTextField(12);
        top.add(districtField);
        top.add(new JLabel("Revival Potential:"));
        potentialCombo = new JComboBox<>(new String[]{"Any", "High", "Medium", "Low"});
        top.add(potentialCombo);
        
        JButton search = new JButton("Search");
        search.addActionListener(e -> refreshTable());
        top.add(search);
        
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> {
            stateField.setText("");
            districtField.setText("");
            potentialCombo.setSelectedIndex(0);
            refreshTable();
        });
        top.add(refresh);

        add(top, BorderLayout.NORTH);

        // Table for villages
        String[] cols = new String[]{"ID", "Name", "State", "District", "Potential", "Created By"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Allow edits for Name, State, District, Potential (cols 1-4)
                return column >= 1 && column <= 4;
            }
        };
        table = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                Object idObj = getModel().getValueAt(convertRowIndexToModel(row), 0);
                if (idObj instanceof Integer && changedIds.contains((Integer) idObj)) {
                    c.setBackground(new Color(255, 250, 205)); // light yellow
                } else {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        };
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Persist edits to DB on cell change
        tableModel.addTableModelListener(evt -> {
            if (evt.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                int row = evt.getFirstRow();
                int col = evt.getColumn();
                if (row >= 0 && col >= 0) {
                    try {
                        int id = (Integer) tableModel.getValueAt(row, 0);
                        String name = (String) tableModel.getValueAt(row, 1);
                        String state = (String) tableModel.getValueAt(row, 2);
                        String district = (String) tableModel.getValueAt(row, 3);
                        String potential = (String) tableModel.getValueAt(row, 4);
                        boolean ok = Database.updateVillageBasic(id, name, state, district, potential);
                        if (ok) {
                            changedIds.add(id);
                            table.repaint();
                        } else {
                            JOptionPane.showMessageDialog(this, "Failed to save changes for ID " + id, "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error saving changes: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        
        // Load initial data
        refreshTable();

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        
        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int villageId = (Integer) tableModel.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete this village?", 
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (Database.deleteVillage(villageId)) {
                        JOptionPane.showMessageDialog(this, "Village deleted successfully.");
                        refreshTable();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete village.", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a village to delete.");
            }
        });
        actions.add(deleteBtn);
        
        JButton mapBtn = new JButton("Open Mapping");
        mapBtn.addActionListener(e -> navigator.accept("mapping"));
        JButton forumBtn = new JButton("Open Forum");
        forumBtn.addActionListener(e -> navigator.accept("forum"));
        actions.add(forumBtn);
        actions.add(mapBtn);
        add(actions, BorderLayout.SOUTH);
    }
    
    /**
     * Refreshes the table with data from the database.
     * Applies current filter criteria if any.
     */
    public void refreshTable() {
        // Clear existing rows
        tableModel.setRowCount(0);
        
        // Get filter values
        String state = stateField.getText().trim();
        String district = districtField.getText().trim();
        String potential = (String) potentialCombo.getSelectedItem();
        
        // Search villages
        List<DatabaseHelper.Village> villages;
        if (state.isEmpty() && district.isEmpty() && (potential == null || potential.equals("Any"))) {
            villages = Database.getAllVillages();
        } else {
            villages = Database.searchVillages(
                state.isEmpty() ? null : state,
                district.isEmpty() ? null : district,
                potential == null || potential.equals("Any") ? null : potential
            );
        }
        
        // Populate table
        for (DatabaseHelper.Village v : villages) {
            Vector<Object> row = new Vector<>();
            row.add(v.id);
            row.add(v.name != null ? v.name : "");
            row.add(v.state != null ? v.state : "");
            row.add(v.district != null ? v.district : "");
            row.add(v.revivalPotential != null ? v.revivalPotential : "");
            row.add(v.createdBy != null ? v.createdBy : "");
            tableModel.addRow(row);
        }
        
        // Update table display
        tableModel.fireTableDataChanged();
        changedIds.clear();
        table.repaint();
    }
}
