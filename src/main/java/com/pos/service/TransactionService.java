package com.pos.service;

import com.pos.model.Transaction;
import com.pos.model.TransactionItem;
import com.pos.util.DatabaseConnection;

import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    // ✅ gi-call sa AdminController - returns generated transaction id and persists items when provided
    public static int addTransaction(double subtotal, double total, String operator, List<TransactionItem> items) {
        String sql = "INSERT INTO transactions (cashier_id, subtotal, tax, total, payment_method, status) " +
                     "VALUES ((SELECT user_id FROM users WHERE username = ? LIMIT 1), ?, 0, ?, 'CASH', 'COMPLETED')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, operator);
            stmt.setDouble(2, subtotal);
            stmt.setDouble(3, total);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs != null && rs.next()) {
                    int txId = rs.getInt(1);
                    if (items != null) {
                        for (TransactionItem it : items) {
                            addTransactionItem(txId, it.getProductId(), it.getProductName(), it.getPrice(), it.getQuantity(), it.getSubtotal());
                        }
                    }
                    return txId;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ✅ gi-call sa CustomerController
    public static int createTransaction(int userId, double subtotal, double tax, double total, String paymentMethod) {
        String sql = "INSERT INTO transactions (cashier_id, subtotal, tax, total, payment_method, status) " +
                     "VALUES (?, ?, ?, ?, ?, 'COMPLETED')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.setDouble(2, subtotal);
            stmt.setDouble(3, tax);
            stmt.setDouble(4, total);
            stmt.setString(5, paymentMethod);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ✅ gi-call sa CustomerController
    public static void addTransactionItem(int transactionId, int productId, String productName,
                                          double price, int quantity, double subtotal) {
        String sql = "INSERT INTO transaction_items (transaction_id, product_id, product_name, price, quantity, subtotal) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            stmt.setInt(2, productId);
            stmt.setString(3, productName);
            stmt.setDouble(4, price);
            stmt.setInt(5, quantity);
            stmt.setDouble(6, subtotal);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ gi-call sa AdminController reports tab
    public static double getTotalSales() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM transactions";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
    // ✅ gi-call sa AdminController reports table - return model.Transaction objects
    public static List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.transaction_id, t.transaction_date, t.subtotal, t.tax, t.total, t.payment_method, t.status, u.user_id, u.username " +
                     "FROM transactions t " +
                     "LEFT JOIN users u ON t.cashier_id = u.user_id " +
                     "ORDER BY t.transaction_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Transaction tx = new Transaction();
                int txId = rs.getInt("transaction_id");
                tx.setTransactionId(txId);
                tx.setCashierId(rs.getInt("user_id"));
                tx.setCashierName(rs.getString("username"));
                tx.setTransactionDate(rs.getTimestamp("transaction_date").toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                tx.setSubtotal(rs.getDouble("subtotal"));
                tx.setTax(rs.getDouble("tax"));
                tx.setTotal(rs.getDouble("total"));
                tx.setPaymentMethod(rs.getString("payment_method"));
                tx.setStatus(rs.getString("status"));
                tx.setItems(getTransactionItems(txId));
                list.add(tx);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ✅ Get transaction items for a specific transaction - used in reports Details column
    public static List<TransactionItem> getTransactionItems(int transactionId) {
        List<TransactionItem> items = new ArrayList<>();
        String sql = "SELECT transaction_item_id, transaction_id, product_id, product_name, price, quantity, subtotal " +
                     "FROM transaction_items WHERE transaction_id = ? ORDER BY transaction_item_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TransactionItem item = new TransactionItem();
                    item.setItemId(rs.getInt("transaction_item_id"));
                    item.setTransactionId(rs.getInt("transaction_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setPrice(rs.getDouble("price"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
}