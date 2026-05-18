package com.pharmago.database;

import com.pharmago.model.Medicine;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data access for medicines table.
 */
public class MedicineDAO {

    public List<Medicine> findAll() throws SQLException {
        return search(null);
    }

    public List<Medicine> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM medicines";
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        if (hasKeyword) {
            sql += " WHERE name LIKE ? OR category LIKE ? OR manufacturer LIKE ?";
        }
        sql += " ORDER BY name";

        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Optional<Medicine> findById(int id) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE medicine_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(Medicine medicine) throws SQLException {
        String sql = "INSERT INTO medicines (name, category, manufacturer, unit_price, "
                + "stock_qty, expiry_date, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindMedicine(ps, medicine);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean update(Medicine medicine) throws SQLException {
        String sql = "UPDATE medicines SET name=?, category=?, manufacturer=?, unit_price=?, "
                + "stock_qty=?, expiry_date=?, description=? WHERE medicine_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindMedicine(ps, medicine);
            ps.setInt(8, medicine.getMedicineId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int medicineId) throws SQLException {
        String sql = "DELETE FROM medicines WHERE medicine_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStock(int medicineId, int newQty) throws SQLException {
        String sql = "UPDATE medicines SET stock_qty = ? WHERE medicine_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newQty);
            ps.setInt(2, medicineId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean reduceStock(Connection conn, int medicineId, int qty) throws SQLException {
        String sql = "UPDATE medicines SET stock_qty = stock_qty - ? "
                + "WHERE medicine_id = ? AND stock_qty >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, medicineId);
            ps.setInt(3, qty);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindMedicine(PreparedStatement ps, Medicine m) throws SQLException {
        ps.setString(1, m.getName());
        ps.setString(2, m.getCategory());
        ps.setString(3, m.getManufacturer());
        ps.setBigDecimal(4, m.getUnitPrice());
        ps.setInt(5, m.getStockQty());
        if (m.getExpiryDate() != null) {
            ps.setDate(6, Date.valueOf(m.getExpiryDate()));
        } else {
            ps.setNull(6, Types.DATE);
        }
        ps.setString(7, m.getDescription());
    }

    private Medicine mapRow(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();
        m.setMedicineId(rs.getInt("medicine_id"));
        m.setName(rs.getString("name"));
        m.setCategory(rs.getString("category"));
        m.setManufacturer(rs.getString("manufacturer"));
        m.setUnitPrice(rs.getBigDecimal("unit_price"));
        m.setStockQty(rs.getInt("stock_qty"));
        Date exp = rs.getDate("expiry_date");
        if (exp != null) {
            m.setExpiryDate(exp.toLocalDate());
        }
        m.setDescription(rs.getString("description"));
        return m;
    }
}
