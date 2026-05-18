package com.pharmago.ui;

import com.pharmago.service.AuthService;
import com.pharmago.ui.panels.BillingPanel;
import com.pharmago.ui.panels.WorkerInvoicesPanel;
import com.pharmago.util.SessionManager;
import com.pharmago.util.UIStyleUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Main window for Worker users (billing, medicine search, and invoice history).
 */
public class WorkerDashboardFrame extends JFrame {

    private final AuthService authService = new AuthService();

    public WorkerDashboardFrame() {
        setTitle("PharmaGo - Worker Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 720);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyleUtils.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyleUtils.PRIMARY);
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        String name = SessionManager.getCurrentUser() != null
                ? SessionManager.getCurrentUser().getFullName()
                : "Worker";
        JLabel welcome = new JLabel("Worker Dashboard — " + name);
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton logoutBtn = UIStyleUtils.createSecondaryButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        header.add(welcome, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        BillingPanel billingPanel = new BillingPanel();
        WorkerInvoicesPanel invoicesPanel = new WorkerInvoicesPanel();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("New Bill", billingPanel);
        tabs.addTab("My Invoices", invoicesPanel);

        billingPanel.setOnInvoiceCreated(() -> {
            invoicesPanel.refresh();
            tabs.setSelectedComponent(invoicesPanel);
        });

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        getContentPane().add(root);
    }

    private void logout() {
        authService.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
