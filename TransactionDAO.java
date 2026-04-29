package dao;

import model.Transaction;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;

/**
 * Data Access Object for the transactions table.
 */
public class TransactionDAO {

    // ── INSERT a new transaction ─────────────────────────────────
    public boolean addTransaction(Transaction t) {
        String sql = "INSERT INTO transactions (user_id, book_id, quantity, total, date) VALUES (?,?,?,?,NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, t.getUserId());
            ps.setInt(2, t.getBookId());
            ps.setInt(3, t.getQuantity());
            ps.setDouble(4, t.getTotal());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error adding transaction: " + e.getMessage());
            return false;
        }
    }

    // ── SELECT transactions for a specific user ───────────────────
    public ArrayList<Transaction> getTransactionsByUser(int userId) {
        ArrayList<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, b.title AS book_title, u.name AS user_name " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.id " +
                     "JOIN users u ON t.user_id = u.id " +
                     "WHERE t.user_id = ? ORDER BY t.date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("Error fetching user transactions: " + e.getMessage());
        }
        return list;
    }

    // ── SELECT ALL transactions (admin) ──────────────────────────
    public ArrayList<Transaction> getAllTransactions() {
        ArrayList<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, b.title AS book_title, u.name AS user_name " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.id " +
                     "JOIN users u ON t.user_id = u.id " +
                     "ORDER BY t.date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("Error fetching all transactions: " + e.getMessage());
        }
        return list;
    }

    // ── Helper: map row to Transaction ───────────────────────────
    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getInt("id"));
        t.setUserId(rs.getInt("user_id"));
        t.setBookId(rs.getInt("book_id"));
        t.setQuantity(rs.getInt("quantity"));
        t.setTotal(rs.getDouble("total"));
        t.setDate(rs.getTimestamp("date").toLocalDateTime());
        t.setBookTitle(rs.getString("book_title"));
        t.setUserName(rs.getString("user_name"));
        return t;
    }
}
