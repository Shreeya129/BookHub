package service;

import dao.BookDAO;
import model.Book;

import java.util.ArrayList;

/**
 * Service layer for Book operations.
 * All business validation lives here, not in the DAO or UI.
 */
public class BookService {

    private final BookDAO bookDAO = new BookDAO();

    // ── Add book (admin) ─────────────────────────────────────────
    public boolean addBook(String title, String author, double price, int quantity) {
        if (title == null || title.trim().isEmpty())   return false;
        if (author == null || author.trim().isEmpty()) return false;
        if (price <= 0 || quantity < 0)                return false;

        Book book = new Book(title.trim(), author.trim(), price, quantity);
        return bookDAO.addBook(book);
    }

    // ── Get all books ────────────────────────────────────────────
    public ArrayList<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }

    // ── Get single book ──────────────────────────────────────────
    public Book getBookById(int id) {
        return bookDAO.getBookById(id);
    }

    // ── Search ───────────────────────────────────────────────────
    public ArrayList<Book> searchByTitle(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllBooks();
        return bookDAO.searchByTitle(keyword.trim());
    }

    public ArrayList<Book> searchByAuthor(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllBooks();
        return bookDAO.searchByAuthor(keyword.trim());
    }

    // ── Update book (admin) ──────────────────────────────────────
    public boolean updateBook(int id, String title, String author, double price, int quantity) {
        if (title == null || title.trim().isEmpty())   return false;
        if (author == null || author.trim().isEmpty()) return false;
        if (price <= 0 || quantity < 0)                return false;

        Book book = new Book(id, title.trim(), author.trim(), price, quantity);
        return bookDAO.updateBook(book);
    }

    // ── Delete book (admin) ──────────────────────────────────────
    public boolean deleteBook(int id) {
        return bookDAO.deleteBook(id);
    }

    // ── Reduce stock after purchase ──────────────────────────────
    public boolean reduceQuantity(int bookId, int qty) {
        return bookDAO.reduceQuantity(bookId, qty);
    }
}
