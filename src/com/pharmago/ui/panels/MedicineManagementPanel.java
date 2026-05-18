package com.pharmago.ui.panels;

import com.pharmago.model.Medicine;
import com.pharmago.service.MedicineService;
import com.pharmago.util.UIStyleUtils;
import com.pharmago.util.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Admin panel: add, update, delete, and search medicines.
 */
public class MedicineManagementPanel extends JPanel {

    private final MedicineService medicineService = new MedicineService();
    private final MedicineTableModel tableModel = new MedicineTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(18);

    private final JTextField nameField = new JTextField(16);
    private final JTextField categoryField = new JTextField(16);
    private final JTextField manufacturerField = new JTextField(16);
    private final JTextField priceField = new JTextField(8);
    private final JTextField stockField = new JTextField(8);
    private final JTextField expiryField = new JTextField(10);
    private final JTextField descriptionField = new JTextField(20);

    private Integer editingId = null;

    public MedicineManagementPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyleUtils.BACKGROUND);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        initUI();
        loadMedicines(null);
    }

    private void initUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Search:"));
        top.add(searchField);
        JButton searchBtn = UIStyleUtils.createSecondaryButton("Search");
        searchBtn.addActionListener(e -> loadMedicines(searchField.getText()));
        top.add(searchBtn);
        JButton refreshBtn = UIStyleUtils.createSecondaryButton("Show All");
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            loadMedicines(null);
        });
        top.add(refreshBtn);

        UIStyleUtils.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildFormPanel() {
        JPanel form = UIStyleUtils.createCardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        addField(form, gbc, 0, "Name", nameField);
        addField(form, gbc, 1, "Category", categoryField);
        addField(form, gbc, 2, "Manufacturer", manufacturerField);
        addField(form, gbc, 3, "Price", priceField);
        addField(form, gbc, 4, "Stock", stockField);
        addField(form, gbc, 5, "Expiry (yyyy-MM-dd)", expiryField);
        gbc.gridx = 0;
        gbc.gridy = 6;
        form.add(new JLabel("Description"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        form.add(descriptionField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        JButton addBtn = UIStyleUtils.createPrimaryButton("Add");
        addBtn.addActionListener(e -> saveMedicine(false));
        JButton updateBtn = UIStyleUtils.createSecondaryButton("Update");
        updateBtn.addActionListener(e -> saveMedicine(true));
        JButton deleteBtn = UIStyleUtils.createDangerButton("Delete");
        deleteBtn.addActionListener(e -> deleteMedicine());
        JButton clearBtn = UIStyleUtils.createSecondaryButton("Clear");
        clearBtn.addActionListener(e -> clearForm());
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 4;
        form.add(buttons, gbc);
        return form;
    }

    private void addField(JPanel form, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = (row % 2) * 2;
        gbc.gridy = row / 2;
        gbc.gridwidth = 1;
        form.add(new JLabel(label), gbc);
        gbc.gridx++;
        form.add(field, gbc);
    }

    private void loadMedicines(String keyword) {
        try {
            List<Medicine> list = keyword == null || keyword.isBlank()
                    ? medicineService.getAllMedicines()
                    : medicineService.searchMedicines(keyword);
            tableModel.setMedicines(list);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private Medicine buildFromForm() {
        Medicine m = new Medicine();
        if (editingId != null) {
            m.setMedicineId(editingId);
        }
        m.setName(nameField.getText().trim());
        m.setCategory(categoryField.getText().trim());
        m.setManufacturer(manufacturerField.getText().trim());
        m.setUnitPrice(ValidationUtils.parsePrice(priceField.getText(), "Price"));
        m.setStockQty(ValidationUtils.parseNonNegativeInt(stockField.getText(), "Stock"));
        m.setExpiryDate(ValidationUtils.parseOptionalDate(expiryField.getText(), "Expiry date"));
        m.setDescription(descriptionField.getText().trim());
        return m;
    }

    private void saveMedicine(boolean update) {
        try {
            Medicine medicine = buildFromForm();
            if (update) {
                if (editingId == null) {
                    JOptionPane.showMessageDialog(this, "Select a medicine to update.");
                    return;
                }
                medicineService.updateMedicine(medicine);
                JOptionPane.showMessageDialog(this, "Medicine updated.");
            } else {
                medicineService.addMedicine(medicine);
                JOptionPane.showMessageDialog(this, "Medicine added.");
            }
            clearForm();
            loadMedicines(searchField.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteMedicine() {
        if (editingId == null) {
            JOptionPane.showMessageDialog(this, "Select a medicine to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this medicine?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            medicineService.deleteMedicine(editingId);
            clearForm();
            loadMedicines(searchField.getText());
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void fillFormFromSelection() {
        Medicine m = tableModel.getMedicineAt(table.getSelectedRow());
        if (m == null) {
            return;
        }
        editingId = m.getMedicineId();
        nameField.setText(m.getName());
        categoryField.setText(m.getCategory());
        manufacturerField.setText(m.getManufacturer() != null ? m.getManufacturer() : "");
        priceField.setText(m.getUnitPrice().toPlainString());
        stockField.setText(String.valueOf(m.getStockQty()));
        expiryField.setText(m.getExpiryDate() != null ? m.getExpiryDate().toString() : "");
        descriptionField.setText(m.getDescription() != null ? m.getDescription() : "");
    }

    private void clearForm() {
        editingId = null;
        nameField.setText("");
        categoryField.setText("");
        manufacturerField.setText("");
        priceField.setText("");
        stockField.setText("");
        expiryField.setText("");
        descriptionField.setText("");
        table.clearSelection();
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
