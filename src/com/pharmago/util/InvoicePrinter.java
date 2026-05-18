package com.pharmago.util;

import com.pharmago.model.Invoice;
import com.pharmago.model.InvoiceItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Shows a dialog window with complete invoice details.
 */
public final class InvoicePrinter {

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private InvoicePrinter() {
    }

    /** Opens an invoice details dialog (replaces system print dialog). */
    public static void print(Invoice invoice) {
        showInvoiceDialog(invoice, null);
    }

    public static void showInvoiceDialog(Invoice invoice, Component parent) {
        if (invoice == null) {
            return;
        }

        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        String dialogTitle = "Invoice — " + invoice.getInvoiceNumber();

        JDialog dialog;
        if (owner instanceof Frame frame) {
            dialog = new JDialog(frame, dialogTitle, true);
        } else if (owner instanceof Dialog ownerDialog) {
            dialog = new JDialog(ownerDialog, dialogTitle, true);
        } else {
            dialog = new JDialog((Frame) null, dialogTitle, true);
        }

        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.getContentPane().setBackground(UIStyleUtils.BACKGROUND);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UIStyleUtils.BACKGROUND);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Header
        JPanel header = UIStyleUtils.createCardPanel();
        header.setLayout(new GridLayout(0, 1, 4, 4));
        JLabel title = new JLabel("PharmaGo Pharmacy");
        title.setFont(UIStyleUtils.TITLE_FONT);
        title.setForeground(UIStyleUtils.PRIMARY_DARK);
        header.add(title);
        header.add(infoLabel("Invoice No:  " + invoice.getInvoiceNumber()));
        if (invoice.getInvoiceDate() != null) {
            header.add(infoLabel("Date & Time: " + DT_FMT.format(invoice.getInvoiceDate())));
        }
        String worker = invoice.getWorkerName() != null ? invoice.getWorkerName() : "—";
        header.add(infoLabel("Cashier:     " + worker));

        // Line items table
        InvoiceItemTableModel model = new InvoiceItemTableModel(invoice.getItems());
        JTable table = new JTable(model);
        UIStyleUtils.styleTable(table);
        table.setPreferredScrollableViewportSize(new Dimension(520, Math.min(220, 28 + invoice.getItems().size() * 28)));

        JPanel tableCard = UIStyleUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        JLabel itemsTitle = new JLabel("Medicine details");
        itemsTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        itemsTitle.setForeground(UIStyleUtils.TEXT);
        tableCard.add(itemsTitle, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        // Total footer
        JPanel footer = UIStyleUtils.createCardPanel();
        footer.setLayout(new BorderLayout());
        JLabel total = new JLabel(String.format("Grand Total:  Rs. %.2f",
                invoice.getTotalAmount().doubleValue()));
        total.setFont(new Font("Segoe UI", Font.BOLD, 18));
        total.setForeground(UIStyleUtils.PRIMARY_DARK);
        total.setHorizontalAlignment(SwingConstants.RIGHT);
        footer.add(total, BorderLayout.EAST);

        JLabel thanks = new JLabel("Thank you for your purchase!");
        thanks.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        thanks.setForeground(UIStyleUtils.MUTED);
        thanks.setBorder(new EmptyBorder(8, 0, 0, 0));
        footer.add(thanks, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(tableCard, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton closeBtn = UIStyleUtils.createPrimaryButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        buttons.add(closeBtn);

        dialog.add(root, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setMinimumSize(new Dimension(560, 400));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static JLabel infoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(UIStyleUtils.TEXT);
        return label;
    }

    private static class InvoiceItemTableModel extends AbstractTableModel {

        private final String[] columns = {"Medicine", "Qty", "Unit Price (Rs.)", "Line Total (Rs.)"};
        private final List<InvoiceItem> items;

        InvoiceItemTableModel(List<InvoiceItem> items) {
            this.items = items != null ? items : List.of();
        }

        @Override
        public int getRowCount() {
            return items.size();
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
            InvoiceItem item = items.get(row);
            return switch (column) {
                case 0 -> item.getMedicineName();
                case 1 -> item.getQuantity();
                case 2 -> String.format("%.2f", item.getUnitPrice().doubleValue());
                case 3 -> String.format("%.2f", item.getLineTotal().doubleValue());
                default -> "";
            };
        }
    }
}
