package com.pharmago.service;

import com.pharmago.database.UserDAO;
import com.pharmago.model.User;
import com.pharmago.model.User.Role;
import com.pharmago.util.PasswordUtils;
import com.pharmago.util.ValidationUtils;

import java.sql.SQLException;
import java.util.List;

/**
 * Admin operations for worker accounts.
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public List<User> getAllWorkers() throws SQLException {
        return userDAO.findAllWorkers();
    }

    public int addWorker(String username, String password, String fullName) throws SQLException {
        ValidationUtils.validateUsername(username);
        ValidationUtils.validatePassword(password);
        ValidationUtils.requireNonBlank(fullName, "Full name");

        if (userDAO.usernameExists(username.trim(), null)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setFullName(fullName.trim());
        user.setRole(Role.WORKER);
        user.setActive(true);

        return userDAO.insert(user, PasswordUtils.hash(password));
    }

    public boolean updateWorker(User user) throws SQLException {
        ValidationUtils.requireNonBlank(user.getFullName(), "Full name");
        ValidationUtils.requireNonBlank(user.getUsername(), "Username");
        return userDAO.update(user);
    }

    public boolean resetPassword(int userId, String newPassword) throws SQLException {
        ValidationUtils.validatePassword(newPassword);
        return userDAO.updatePassword(userId, PasswordUtils.hash(newPassword));
    }

    public boolean deleteWorker(int userId) throws SQLException {
        return userDAO.delete(userId);
    }
}
