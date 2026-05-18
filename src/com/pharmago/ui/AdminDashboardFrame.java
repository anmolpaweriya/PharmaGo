package com.pharmago.ui;

import com.pharmago.service.AuthService;
import com.pharmago.ui.panels.InventoryPanel;
import com.pharmago.ui.panels.MedicineManagementPanel;
import com.pharmago.ui.panels.SalesHistoryPanel;
import com.pharmago.ui.panels.WorkerManagementPanel;
import com.pharmago.util.SessionManager;
import com.pharmago.util.UIStyleUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
 
public class AdminDashboardFrame extends JFrame {

    private final AuthService authService = new AuthService();

    public AdminDashboardFrame() {
        setTitle("PharmaGo - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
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
                : "Admin";
        JLabel welcome = new JLabel("Welcome, " + name);
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton logoutBtn = UIStyleUtils.createSecondaryButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        header.add(welcome, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Medicines", new MedicineManagementPanel());
        tabs.addTab("Inventory", new InventoryPanel());
        tabs.addTab("Workers", new WorkerManagementPanel());
        tabs.addTab("Sales History", new SalesHistoryPanel());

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
