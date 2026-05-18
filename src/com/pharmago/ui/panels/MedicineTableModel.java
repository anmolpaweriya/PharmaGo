package com.pharmago.ui.panels;

import com.pharmago.model.Medicine;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Table model for medicine listings.
 */
public class MedicineTableModel extends AbstractTableModel {

    private final String[] columns = {
            "ID", "Name", "Category", "Manufacturer", "Price", "Stock", "Expiry"
    };
    private List<Medicine> medicines = new ArrayList<>();

    public void setMedicines(List<Medicine> medicines) {
        this.medicines = medicines != null ? medicines : new ArrayList<>();
        fireTableDataChanged();
    }

    public Medicine getMedicineAt(int row) {
        if (row < 0 || row >= medicines.size()) {
            return null;
        }
        return medicines.get(row);
    }

    @Override
    public int getRowCount() {
        return medicines.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Medicine m = medicines.get(row);
        return switch (column) {
            case 0 -> m.getMedicineId();
            case 1 -> m.getName();
            case 2 -> m.getCategory();
            case 3 -> m.getManufacturer() != null ? m.getManufacturer() : "";
            case 4 -> m.getUnitPrice();
            case 5 -> m.getStockQty();
            case 6 -> m.getExpiryDate() != null ? m.getExpiryDate().toString() : "";
            default -> "";
        };
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
