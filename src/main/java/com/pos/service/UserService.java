package com.pos.service;

import com.pos.model.User;
import com.pos.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    public static User authenticateUser(String username, String password) {
        String sql = "SELECT user_id, username, password, email, role, active " +
                     "FROM users WHERE LOWER(username) = LOWER(?) AND password = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            stmt.setString(2, password.trim());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapUser(rs);
                    return user.isActive() ? user : null;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean userExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void ensureDefaultUsers() {
        if (!userExists("admin")) {
            addUser("admin", "admin123", "ADMIN", "");
        }
        if (!userExists("cashier1")) {
            addUser("cashier1", "cashier123", "CASHIER", "");
        }
        if (!userExists("cashier2")) {
            addUser("cashier2", "cashier123", "CASHIER", "");
        }
        if (!userExists("customer1")) {
            addUser("customer1", "customer123", "CUSTOMER", "");
        }
    }

    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, username, password, email, role, active FROM users ORDER BY user_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) users.add(mapUser(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    // ✅ AdminController calls: addUser(username, password, role, "ACTIVE")
    // Fix: swap email/role para match ang AdminController call
    public static boolean addUser(String username, String password, String role, String ignored) {
        String normalizedRole = role == null ? "CUSTOMER" : role.trim().toUpperCase();
        if (!normalizedRole.matches("ADMIN|CASHIER|CUSTOMER")) {
            normalizedRole = "CUSTOMER";
        }

        String sql = "INSERT INTO users (username, password, email, role, active) VALUES (?, ?, ?, ?, 1)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            stmt.setString(2, password.trim());
            stmt.setString(3, username.trim() + "@pos.com");
            stmt.setString(4, normalizedRole);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean updateUser(int userId, String email, String role, boolean active) {
        String sql = "UPDATE users SET email = ?, role = ?, active = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, role);
            stmt.setBoolean(3, active);
            stmt.setInt(4, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("active"));
        return user;
    }
}