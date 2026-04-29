package dao;

import model.Book;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;

/**
 * Data Access Object for the books table.
 * Demonstrates: INSERT, SELECT, UPDATE, DELETE via PreparedStatement.
 */
public class BookDAO {

    // ── CREATE ───────────────────────────────────────────────────
    public boolean addBook(Book book) {
        String sql = "INSERT INTO books (title, author, price, quantity) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setDouble(3, book.getPrice());
            ps.setInt(4, book.getQuantity());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
            return false;
        }
    }

    // ── READ: all books ──────────────────────────────────────────
    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY title";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) books.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("Error fetching books: " + e.getMessage());
        }
        return books;
    }

    // ── READ: single book by ID ──────────────────────────────────
    public Book getBookById(int id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.err.println("Error fetching book: " + e.getMessage());
        }
        return null;
    }

    // ── SEARCH: by title (case-insensitive partial match) ────────
    public ArrayList<Book> searchByTitle(String keyword) {
        ArrayList<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE LOWER(title) LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) books.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("Error searching by title: " + e.getMessage());
        }
        return books;
    }

    // ── SEARCH: by author ────────────────────────────────────────
    public ArrayList<Book> searchByAuthor(String keyword) {
        ArrayList<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE LOWER(author) LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) books.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("Error searching by author: " + e.getMessage());
        }
        return books;
    }

    // ── UPDATE ───────────────────────────────────────────────────
    public boolean updateBook(Book book) {
        String sql = "UPDATE books SET title=?, author=?, price=?, quantity=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setDouble(3, book.getPrice());
            ps.setInt(4, book.getQuantity());
            ps.setInt(5, book.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating book: " + e.getMessage());
            return false;
        }
    }

    // ── UPDATE: reduce quantity after purchase ───────────────────
    public boolean reduceQuantity(int bookId, int qty) {
        String sql = "UPDATE books SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, qty);
            ps.setInt(2, bookId);
            ps.setInt(3, qty);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error reducing quantity: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE ───────────────────────────────────────────────────
    public boolean deleteBook(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
            return false;
        }
    }

    // ── Helper: map ResultSet row to Book ────────────────────────
    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getDouble("price"),
            rs.getInt("quantity")
        );
    }
}
