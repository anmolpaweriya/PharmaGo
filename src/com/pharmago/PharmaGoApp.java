package com.pharmago;

import com.pharmago.database.DBConnection;
import com.pharmago.ui.LoginFrame;
import com.pharmago.util.UIStyleUtils;

import javax.swing.*;

 
public class PharmaGoApp {

    public static void main(String[] args) { 

        SwingUtilities.invokeLater(() -> {
            if (!DBConnection.testConnection()) {
                int choice = JOptionPane.showConfirmDialog(null,
                        "Could not connect to MySQL.\n"
                                + "Check config/db.properties and ensure the database is created.\n\n"
                                + "Open login anyway?",
                        "Database Warning",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (choice != JOptionPane.YES_OPTION) {
                    System.exit(1);
                }
            }
            new LoginFrame().setVisible(true);
        });
    }
}
