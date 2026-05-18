package com.pharmago.ui.panels;

import com.pharmago.model.Invoice;
import com.pharmago.model.InvoiceItem;
import com.pharmago.service.InvoiceService;
import com.pharmago.util.InvoicePrinter;
import com.pharmago.util.UIStyleUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Worker panel: list of own invoices (newest first), with detail preview.
 */
public class WorkerInvoicesPanel extends JPanel {

    private final InvoiceService invoiceService = new InvoiceService();
    private final WorkerInvoiceTableModel tableModel = new WorkerInvoiceTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextArea detailArea = new JTextArea(8, 50);

    public WorkerInvoicesPanel() {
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
                showDetails();
            }
        });

        detailArea.setEditable(false);
        detailArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("My invoices ");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 14));
        heading.setForeground(UIStyleUtils.TEXT);
        top.add(heading, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refreshBtn = UIStyleUtils.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        JButton viewBtn = UIStyleUtils.createPrimaryButton("View Invoice");
        viewBtn.addActionListener(e -> viewSelectedInvoice());
        actions.add(refreshBtn);
        actions.add(viewBtn);
        top.add(actions, BorderLayout.EAST);

        JPanel south = UIStyleUtils.createCardPanel();
        south.setLayout(new BorderLayout());
        south.add(new JLabel("Selected invoice summary"), BorderLayout.NORTH);
        south.add(new JScrollPane(detailArea), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    public void refresh() {
        try {
            tableModel.setInvoices(invoiceService.getMyInvoices());
            detailArea.setText("");
            if (tableModel.getRowCount() > 0) {
                table.setRowSelectionInterval(0, 0);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDetails() {
        Invoice summary = tableModel.getInvoiceAt(table.getSelectedRow());
        if (summary == null) {
            detailArea.setText("");
            return;
        }
        try {
            Optional<Invoice> full = invoiceService.getInvoiceDetails(summary.getInvoiceId());
            full.ifPresent(this::renderDetails);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderDetails(Invoice invoice) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        StringBuilder sb = new StringBuilder();
        sb.append("Invoice: ").append(invoice.getInvoiceNumber()).append("\n");
        sb.append("Date: ").append(fmt.format(invoice.getInvoiceDate())).append("\n");
        sb.append("----------------------------------------\n");
        for (InvoiceItem item : invoice.getItems()) {
            sb.append(String.format("%-25s x%d  Rs.%.2f\n",
                    item.getMedicineName(), item.getQuantity(), item.getLineTotal().doubleValue()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL: Rs. %.2f\n", invoice.getTotalAmount().doubleValue()));
        detailArea.setText(sb.toString());
    }

    private void viewSelectedInvoice() {
        Invoice summary = tableModel.getInvoiceAt(table.getSelectedRow());
        if (summary == null) {
            JOptionPane.showMessageDialog(this, "Select an invoice to view.");
            return;
        }
        try {
            invoiceService.getInvoiceDetails(summary.getInvoiceId())
                    .ifPresent(inv -> InvoicePrinter.showInvoiceDialog(inv, this));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class WorkerInvoiceTableModel extends AbstractTableModel {

        private final String[] cols = {"Invoice #", "Date & Time", "Total (Rs.)"};
        private List<Invoice> invoices = new ArrayList<>();
        private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        void setInvoices(List<Invoice> invoices) {
            this.invoices = invoices != null ? invoices : new ArrayList<>();
            fireTableDataChanged();
        }

        Invoice getInvoiceAt(int row) {
            if (row < 0 || row >= invoices.size()) {
                return null;
            }
            return invoices.get(row);
        }

        @Override
        public int getRowCount() {
            return invoices.size();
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
            Invoice inv = invoices.get(row);
            return switch (column) {
                case 0 -> inv.getInvoiceNumber();
                case 1 -> inv.getInvoiceDate() != null ? fmt.format(inv.getInvoiceDate()) : "";
                case 2 -> inv.getTotalAmount();
                default -> "";
            };
        }
    }
}
