package com.pharmago.service;

import com.pharmago.database.DBConnection;
import com.pharmago.database.InvoiceDAO;
import com.pharmago.database.MedicineDAO;
import com.pharmago.model.CartItem;
import com.pharmago.model.Invoice;
import com.pharmago.model.InvoiceItem;
import com.pharmago.util.SessionManager;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Creates invoices, reduces stock, and loads sales history.
 */
public class InvoiceService {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final MedicineDAO medicineDAO = new MedicineDAO();

    public Invoice checkout(List<CartItem> cartItems) throws SQLException {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty.");
        }
        if (!SessionManager.isLoggedIn()) {
            throw new IllegalStateException("No logged-in worker.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String invoiceNumber = invoiceDAO.generateInvoiceNumber(conn);
            LocalDateTime now = LocalDateTime.now();
            BigDecimal total = BigDecimal.ZERO;
            List<InvoiceItem> lineItems = new ArrayList<>();

            for (CartItem cart : cartItems) {
                int medId = cart.getMedicine().getMedicineId();
                int qty = cart.getQuantity();

                if (!medicineDAO.reduceStock(conn, medId, qty)) {
                    conn.rollback();
                    throw new IllegalStateException(
                            "Insufficient stock for: " + cart.getMedicine().getName());
                }

                InvoiceItem item = new InvoiceItem(
                        medId,
                        cart.getMedicine().getName(),
                        qty,
                        cart.getMedicine().getUnitPrice(),
                        cart.getLineTotal());
                lineItems.add(item);
                total = total.add(item.getLineTotal());
            }

            Invoice invoice = new Invoice();
            invoice.setInvoiceNumber(invoiceNumber);
            invoice.setInvoiceDate(now);
            invoice.setWorkerId(SessionManager.getCurrentUser().getUserId());
            invoice.setWorkerName(SessionManager.getCurrentUser().getFullName());
            invoice.setTotalAmount(total);
            invoice.setItems(lineItems);

            int invoiceId = invoiceDAO.insertInvoice(conn, invoice);
            invoice.setInvoiceId(invoiceId);

            for (InvoiceItem item : lineItems) {
                invoiceDAO.insertItem(conn, invoiceId, item);
            }

            conn.commit();
            return invoice;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<Invoice> getSalesHistory() throws SQLException {
        return invoiceDAO.findAll();
    }

    /** Invoices for the logged-in worker, newest first (by created_at). */
    public List<Invoice> getMyInvoices() throws SQLException {
        if (!SessionManager.isLoggedIn()) {
            throw new IllegalStateException("No logged-in worker.");
        }
        int workerId = SessionManager.getCurrentUser().getUserId();
        return invoiceDAO.findByWorkerId(workerId);
    }

    public Optional<Invoice> getInvoiceDetails(int invoiceId) throws SQLException {
        return invoiceDAO.findById(invoiceId);
    }
}
