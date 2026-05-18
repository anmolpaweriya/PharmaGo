package com.pharmago.ui.panels;

import com.pharmago.model.Medicine;
import com.pharmago.service.MedicineService;
import com.pharmago.util.UIStyleUtils;
import com.pharmago.util.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin panel: update medicine stock quantities.
 */
public class InventoryPanel extends JPanel {

    private final MedicineService medicineService = new MedicineService();
    private final MedicineTableModel tableModel = new MedicineTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField stockField = new JTextField(8);
    private final JLabel selectedLabel = new JLabel("No medicine selected");

    public InventoryPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyleUtils.BACKGROUND);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        initUI();
        refresh();
    }

    private void initUI() {
        UIStyleUtils.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Medicine m = tableModel.getMedicineAt(table.getSelectedRow());
                if (m != null) {
                    selectedLabel.setText(m.getName() + " — current stock: " + m.getStockQty());
                    stockField.setText(String.valueOf(m.getStockQty()));
                }
            }
        });

        JPanel bottom = UIStyleUtils.createCardPanel();
        bottom.setLayout(new FlowLayout(FlowLayout.LEFT));
        bottom.add(selectedLabel);
        bottom.add(new JLabel("New stock:"));
        bottom.add(stockField);
        JButton updateBtn = UIStyleUtils.createPrimaryButton("Update Stock");
        updateBtn.addActionListener(e -> updateStock());
        bottom.add(updateBtn);
        JButton refreshBtn = UIStyleUtils.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        bottom.add(refreshBtn);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void refresh() {
        try {
            List<Medicine> list = medicineService.getAllMedicines();
            tableModel.setMedicines(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStock() {
        Medicine m = tableModel.getMedicineAt(table.getSelectedRow());
        if (m == null) {
            JOptionPane.showMessageDialog(this, "Select a medicine first.");
            return;
        }
        try {
            int qty = ValidationUtils.parseNonNegativeInt(stockField.getText(), "Stock");
            medicineService.updateStock(m.getMedicineId(), qty);
            JOptionPane.showMessageDialog(this, "Stock updated.");
            refresh();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
