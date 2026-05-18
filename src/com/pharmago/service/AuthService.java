package com.pharmago.service;

import com.pharmago.database.UserDAO;
import com.pharmago.model.User;
import com.pharmago.util.PasswordUtils;
import com.pharmago.util.SessionManager;
import com.pharmago.util.ValidationUtils;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Handles login and session for users.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public Optional<User> login(String username, String password) throws SQLException {
        ValidationUtils.requireNonBlank(username, "Username");
        ValidationUtils.requireNonBlank(password, "Password");

        Optional<User> userOpt = userDAO.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            throw new IllegalStateException("Account is deactivated. Contact admin.");
        }

        String hash = userDAO.findPasswordHash(user.getUserId());
        if (hash == null || !PasswordUtils.matches(password, hash)) {
            return Optional.empty();
        }

        SessionManager.login(user);
        return Optional.of(user);
    }

    public void logout() {
        SessionManager.logout();
    }
}
