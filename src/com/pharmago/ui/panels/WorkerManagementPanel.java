package com.pharmago.ui.panels;

import com.pharmago.model.User;
import com.pharmago.service.UserService;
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
 * Admin panel: manage worker accounts.
 */
public class WorkerManagementPanel extends JPanel {

    private final UserService userService = new UserService();
    private final WorkerTableModel tableModel = new WorkerTableModel();
    private final JTable table = new JTable(tableModel);

    private final JTextField usernameField = new JTextField(12);
    private final JPasswordField passwordField = new JPasswordField(12);
    private final JTextField fullNameField = new JTextField(16);
    private final JCheckBox activeCheck = new JCheckBox("Active", true);

    private Integer editingId = null;

    public WorkerManagementPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyleUtils.BACKGROUND);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        initUI();
        refresh();
    }

    private void initUI() {
        UIStyleUtils.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        JPanel form = UIStyleUtils.createCardPanel();
        form.setLayout(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Full name:"));
        form.add(fullNameField);
        form.add(activeCheck);

        JButton addBtn = UIStyleUtils.createPrimaryButton("Add Worker");
        addBtn.addActionListener(e -> addWorker());
        JButton updateBtn = UIStyleUtils.createSecondaryButton("Update");
        updateBtn.addActionListener(e -> updateWorker());
        JButton resetBtn = UIStyleUtils.createSecondaryButton("Reset Password");
        resetBtn.addActionListener(e -> resetPassword());
        JButton deleteBtn = UIStyleUtils.createDangerButton("Delete");
        deleteBtn.addActionListener(e -> deleteWorker());
        form.add(addBtn);
        form.add(updateBtn);
        form.add(resetBtn);
        form.add(deleteBtn);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);
    }

    private void refresh() {
        try {
            tableModel.setWorkers(userService.getAllWorkers());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addWorker() {
        try {
            userService.addWorker(
                    usernameField.getText(),
                    new String(passwordField.getPassword()),
                    fullNameField.getText());
            JOptionPane.showMessageDialog(this, "Worker added.");
            clearForm();
            refresh();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateWorker() {
        if (editingId == null) {
            JOptionPane.showMessageDialog(this, "Select a worker to update.");
            return;
        }
        User user = new User();
        user.setUserId(editingId);
        user.setUsername(usernameField.getText());
        user.setFullName(fullNameField.getText());
        user.setRole(User.Role.WORKER);
        user.setActive(activeCheck.isSelected());
 
        try {
            userService.updateWorker(user);
            JOptionPane.showMessageDialog(this, "Worker updated.");
            refresh();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetPassword() {
        if (editingId == null) {
            JOptionPane.showMessageDialog(this, "Select a worker first.");
            return;
        }
        String pwd = new String(passwordField.getPassword());
        if (ValidationUtils.isBlank(pwd)) {
            JOptionPane.showMessageDialog(this, "Enter new password in the password field.");
            return;
        }
        try {
            userService.resetPassword(editingId, pwd);
            JOptionPane.showMessageDialog(this, "Password reset.");
            passwordField.setText("");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteWorker() {
        if (editingId == null) {
            JOptionPane.showMessageDialog(this, "Select a worker to delete.");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Delete this worker?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            userService.deleteWorker(editingId);
            clearForm();
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm() {
        User u = tableModel.getWorkerAt(table.getSelectedRow());
        if (u == null) {
            return;
        }
        editingId = u.getUserId();
        usernameField.setText(u.getUsername()); 
        fullNameField.setText(u.getFullName());
        activeCheck.setSelected(u.isActive());
    }

    private void clearForm() {
        editingId = null;
        usernameField.setText(""); 
        passwordField.setText("");
        fullNameField.setText("");
        activeCheck.setSelected(true);
        table.clearSelection();
    }

    private static class WorkerTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Username", "Full Name", "Active"};
        private List<User> workers = new ArrayList<>();

        void setWorkers(List<User> workers) {
            this.workers = workers != null ? workers : new ArrayList<>();
            fireTableDataChanged();
        }

        User getWorkerAt(int row) {
            if (row < 0 || row >= workers.size()) {
                return null;
            }
            return workers.get(row);
        }

        @Override
        public int getRowCount() {
            return workers.size();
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
            User u = workers.get(row);
            return switch (column) {
                case 0 -> u.getUserId();
                case 1 -> u.getUsername();
                case 2 -> u.getFullName();
                case 3 -> u.isActive() ? "Yes" : "No";
                default -> "";
            };
        }
    }
}
