package service;

import dao.UserDAO;
import model.User;

import java.util.ArrayList;

/**
 * Service layer for User operations.
 * Abstracts business rules from DAO (database) and UI.
 * Demonstrates: Abstraction
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    // ── Register ─────────────────────────────────────────────────
    public boolean register(String name, String email, String password) {
        if (name == null || name.trim().isEmpty())     return false;
        if (email == null || !email.contains("@"))     return false;
        if (password == null || password.length() < 4) return false;
        if (userDAO.emailExists(email))                return false;   // duplicate check

        User user = new User(name.trim(), email.trim(), password, "USER");
        return userDAO.registerUser(user);
    }

    // ── Login ─────────────────────────────────────────────────────
    public User login(String email, String password) {
        if (email == null || password == null) return null;
        return userDAO.login(email.trim(), password);
    }

    // ── Admin: view all users ─────────────────────────────────────
    public ArrayList<User> getAllUsers() {
        return userDAO.getAllUsers();
    }
}
