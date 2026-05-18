package com.pharmago.ui;

import com.pharmago.model.User;
import com.pharmago.service.AuthService;
import com.pharmago.util.UIStyleUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Optional;
 
public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginFrame() {
        setTitle("PharmaGo - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyleUtils.BACKGROUND);
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        JLabel title = UIStyleUtils.createTitleLabel("PharmaGo");
        JLabel subtitle = new JLabel("Pharmacy Inventory & Billing");
        subtitle.setFont(UIStyleUtils.SUBTITLE_FONT);
        subtitle.setForeground(UIStyleUtils.MUTED);
        header.add(title);
        header.add(subtitle);

        JPanel card = UIStyleUtils.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(new JLabel("Username"), gbc);
        gbc.gridy++;
        card.add(usernameField, gbc);
        gbc.gridy++;
        card.add(new JLabel("Password"), gbc);
        gbc.gridy++;
        card.add(passwordField, gbc);
        gbc.gridy++;
        gbc.insets = new Insets(16, 6, 6, 6);
        JButton loginBtn = UIStyleUtils.createPrimaryButton("Login");
        loginBtn.addActionListener(e -> handleLogin());
        card.add(loginBtn, gbc);

 
        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);

        getContentPane().add(root);
        getRootPane().setDefaultButton(loginBtn);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            Optional<User> userOpt = authService.login(username, password);
            if (userOpt.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            User user = userOpt.get();
            dispose();
            if (user.getRole() == User.Role.ADMIN) {
                new AdminDashboardFrame().setVisible(true);
            } else {
                new WorkerDashboardFrame().setVisible(true);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
