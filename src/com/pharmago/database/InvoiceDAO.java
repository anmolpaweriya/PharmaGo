package com.pharmago.database;

import com.pharmago.model.Invoice;
import com.pharmago.model.InvoiceItem;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data access for invoices and invoice_items.
 */
public class InvoiceDAO {

    public String generateInvoiceNumber(Connection conn) throws SQLException {
        String prefix = "INV-" + java.time.LocalDate.now().toString().replace("-", "");
        String sql = "SELECT COUNT(*) + 1 AS seq FROM invoices "
                + "WHERE invoice_number LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int seq = 1;
                if (rs.next()) {
                    seq = rs.getInt("seq");
                }
                return String.format("%s-%04d", prefix, seq);
            }
        }
    }

    public int insertInvoice(Connection conn, Invoice invoice) throws SQLException {
        String sql = "INSERT INTO invoices (invoice_number, invoice_date, worker_id, total_amount) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, invoice.getInvoiceNumber());
            ps.setTimestamp(2, Timestamp.valueOf(invoice.getInvoiceDate()));
            ps.setInt(3, invoice.getWorkerId());
            ps.setBigDecimal(4, invoice.getTotalAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void insertItem(Connection conn, int invoiceId, InvoiceItem item) throws SQLException {
        String sql = "INSERT INTO invoice_items (invoice_id, medicine_id, medicine_name, "
                + "quantity, unit_price, line_total) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            ps.setInt(2, item.getMedicineId());
            ps.setString(3, item.getMedicineName());
            ps.setInt(4, item.getQuantity());
            ps.setBigDecimal(5, item.getUnitPrice());
            ps.setBigDecimal(6, item.getLineTotal());
            ps.executeUpdate();
        }
    }

    public List<Invoice> findByWorkerId(int workerId) throws SQLException {
        String sql = "SELECT i.*, u.full_name AS worker_name FROM invoices i "
                + "JOIN users u ON i.worker_id = u.user_id "
                + "WHERE i.worker_id = ? "
                + "ORDER BY i.created_at DESC";
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, workerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHeader(rs));
                }
            }
        }
        return list;
    }

    public List<Invoice> findAll() throws SQLException {
        String sql = "SELECT i.*, u.full_name AS worker_name FROM invoices i "
                + "JOIN users u ON i.worker_id = u.user_id "
                + "ORDER BY i.created_at DESC";
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapHeader(rs));
            }
        }
        return list;
    }

    public Optional<Invoice> findById(int invoiceId) throws SQLException {
        String sql = "SELECT i.*, u.full_name AS worker_name FROM invoices i "
                + "JOIN users u ON i.worker_id = u.user_id WHERE i.invoice_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Invoice invoice = mapHeader(rs);
                    invoice.setItems(findItems(conn, invoiceId));
                    return Optional.of(invoice);
                }
            }
        }
        return Optional.empty();
    }

    private List<InvoiceItem> findItems(Connection conn, int invoiceId) throws SQLException {
        String sql = "SELECT * FROM invoice_items WHERE invoice_id = ?";
        List<InvoiceItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InvoiceItem item = new InvoiceItem();
                    item.setItemId(rs.getInt("item_id"));
                    item.setInvoiceId(rs.getInt("invoice_id"));
                    item.setMedicineId(rs.getInt("medicine_id"));
                    item.setMedicineName(rs.getString("medicine_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setLineTotal(rs.getBigDecimal("line_total"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private Invoice mapHeader(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice();
        inv.setInvoiceId(rs.getInt("invoice_id"));
        inv.setInvoiceNumber(rs.getString("invoice_number"));
        Timestamp ts = rs.getTimestamp("invoice_date");
        if (ts != null) {
            inv.setInvoiceDate(ts.toLocalDateTime());
        }
        inv.setWorkerId(rs.getInt("worker_id"));
        inv.setWorkerName(rs.getString("worker_name"));
        inv.setTotalAmount(rs.getBigDecimal("total_amount"));
        return inv;
    }
}
