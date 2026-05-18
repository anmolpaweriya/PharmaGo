package com.pharmago.ui.panels;

import com.pharmago.model.Invoice;
import com.pharmago.model.CartItem;
import com.pharmago.model.Medicine;
import com.pharmago.service.CartService;
import com.pharmago.service.InvoiceService;
import com.pharmago.service.MedicineService;
import com.pharmago.util.InvoicePrinter;
import com.pharmago.util.UIStyleUtils;
import com.pharmago.util.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Worker panel: search medicines, cart, and checkout.
 */
public class BillingPanel extends JPanel {

    private final MedicineService medicineService = new MedicineService();
    private final CartService cartService = new CartService();
    private final InvoiceService invoiceService = new InvoiceService();

    private final MedicineTableModel medicineModel = new MedicineTableModel();
    private final JTable medicineTable = new JTable(medicineModel);
    private final CartTableModel cartModel = new CartTableModel();
    private final JTable cartTable = new JTable(cartModel);

    private final JTextField searchField = new JTextField(16);
    private final JTextField qtyField = new JTextField(5);
    private final JLabel totalLabel = new JLabel("Cart total: Rs. 0.00");

    private Runnable onInvoiceCreated;

    public BillingPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyleUtils.BACKGROUND);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        qtyField.setText("1");
        initUI();
        loadMedicines("");
    }

    /** Called after a bill is generated so the invoice list can refresh. */
    public void setOnInvoiceCreated(Runnable onInvoiceCreated) {
        this.onInvoiceCreated = onInvoiceCreated;
    }

    private void initUI() {
        UIStyleUtils.styleTable(medicineTable);
        UIStyleUtils.styleTable(cartTable);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search medicine:"));
        searchBar.add(searchField);
        JButton searchBtn = UIStyleUtils.createSecondaryButton("Search");
        searchBtn.addActionListener(e -> loadMedicines(searchField.getText()));
        searchBar.add(searchBtn);
        searchBar.add(new JLabel("Qty:"));
        searchBar.add(qtyField);
        JButton addBtn = UIStyleUtils.createPrimaryButton("Add to Cart");
        addBtn.addActionListener(e -> addToCart());
        searchBar.add(addBtn);

        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cartButtons.setOpaque(false);
        cartButtons.add(totalLabel);
        JButton removeBtn = UIStyleUtils.createSecondaryButton("Remove Line");
        removeBtn.addActionListener(e -> removeFromCart());
        JButton clearBtn = UIStyleUtils.createDangerButton("Clear Cart");
        clearBtn.addActionListener(e -> {
            cartService.clear();
            refreshCart();
        });
        JButton checkoutBtn = UIStyleUtils.createPrimaryButton("Generate Bill");
        checkoutBtn.addActionListener(e -> checkout());
        cartButtons.add(removeBtn);
        cartButtons.add(clearBtn);
        cartButtons.add(checkoutBtn);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildMedicinePane(searchBar),
                buildCartPane(cartButtons));
        split.setResizeWeight(0.55);

        add(split, BorderLayout.CENTER);
    }

    private JPanel buildMedicinePane(JPanel searchBar) {
        JPanel p = UIStyleUtils.createCardPanel();
        p.setLayout(new BorderLayout(8, 8));
        p.add(searchBar, BorderLayout.NORTH);
        p.add(new JScrollPane(medicineTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildCartPane(JPanel cartButtons) {
        JPanel p = UIStyleUtils.createCardPanel();
        p.setLayout(new BorderLayout(8, 8));
        p.add(new JLabel("Shopping cart"), BorderLayout.NORTH);
        p.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        p.add(cartButtons, BorderLayout.SOUTH);
        return p;
    }

    private void loadMedicines(String keyword) {
        try {
            List<Medicine> list = medicineService.searchMedicines(keyword);
            medicineModel.setMedicines(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addToCart() {
        Medicine m = medicineModel.getMedicineAt(medicineTable.getSelectedRow());
        if (m == null) {
            JOptionPane.showMessageDialog(this, "Select a medicine first.");
            return;
        }
        try {
            int qty = ValidationUtils.parsePositiveInt(qtyField.getText(), "Quantity");
            cartService.addToCart(m, qty);
            refreshCart();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a cart line to remove.");
            return;
        }
        cartService.removeAt(row);
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setItems(cartService.getItems());
        totalLabel.setText(String.format("Cart total: Rs. %.2f", cartService.getCartTotal().doubleValue()));
    }

    private void checkout() {
        if (cartService.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }
        try {
            Invoice invoice = invoiceService.checkout(cartService.getItems());
            cartService.clear();
            refreshCart();
            loadMedicines(searchField.getText());

            if (onInvoiceCreated != null) {
                onInvoiceCreated.run();
            }

            invoiceService.getInvoiceDetails(invoice.getInvoiceId())
                    .ifPresent(inv -> InvoicePrinter.showInvoiceDialog(inv, this));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Checkout", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class CartTableModel extends AbstractTableModel {
        private final String[] cols = {"Medicine", "Qty", "Price", "Total"};
        private List<CartItem> items = new ArrayList<>();

        void setItems(List<CartItem> items) {
            this.items = items != null ? items : new ArrayList<>();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return items.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int column) {
            return cols[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            CartItem c = items.get(row);
            return switch (column) {
                case 0 -> c.getMedicine().getName();
                case 1 -> c.getQuantity();
                case 2 -> c.getMedicine().getUnitPrice();
                case 3 -> c.getLineTotal();
                default -> "";
            };
        }
    }
}
