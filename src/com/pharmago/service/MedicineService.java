package com.pharmago.service;

import com.pharmago.database.MedicineDAO;
import com.pharmago.model.Medicine;
import com.pharmago.util.ValidationUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for medicine CRUD and stock.
 */
public class MedicineService {

    private final MedicineDAO medicineDAO = new MedicineDAO();

    public List<Medicine> getAllMedicines() throws SQLException {
        return medicineDAO.findAll();
    }

    public List<Medicine> searchMedicines(String keyword) throws SQLException {
        return medicineDAO.search(keyword);
    }

    public Optional<Medicine> getMedicineById(int id) throws SQLException {
        return medicineDAO.findById(id);
    }

    public int addMedicine(Medicine medicine) throws SQLException {
        validateMedicine(medicine);
        return medicineDAO.insert(medicine);
    }

    public boolean updateMedicine(Medicine medicine) throws SQLException {
        if (medicine.getMedicineId() <= 0) {
            throw new IllegalArgumentException("Invalid medicine ID.");
        }
        validateMedicine(medicine);
        return medicineDAO.update(medicine);
    }

    public boolean deleteMedicine(int medicineId) throws SQLException {
        return medicineDAO.delete(medicineId);
    }

    public boolean updateStock(int medicineId, int newQty) throws SQLException {
        if (newQty < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        return medicineDAO.updateStock(medicineId, newQty);
    }

    public void validateMedicine(Medicine medicine) {
        ValidationUtils.requireNonBlank(medicine.getName(), "Medicine name");
        ValidationUtils.requireNonBlank(medicine.getCategory(), "Category");
        if (medicine.getUnitPrice() == null
                || medicine.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit price must be zero or greater.");
        }
        if (medicine.getStockQty() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
    }
}
