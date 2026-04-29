package service;

import dao.TransactionDAO;
import model.Book;
import model.Transaction;

import java.util.ArrayList;

/**
 * Service layer for Transaction operations.
 * Coordinates between BookService and TransactionDAO to execute a purchase.
 */
public class TransactionService {

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final BookService    bookService    = new BookService();

    /**
     * Buy a book: validates stock, reduces quantity, records transaction.
     * @return "SUCCESS" or an error message string
     */
    public String buyBook(int userId, int bookId, int quantity) {
        // 1. Validate quantity
        if (quantity <= 0) return "Quantity must be at least 1.";

        // 2. Fetch book and check availability
        Book book = bookService.getBookById(bookId);
        if (book == null)                    return "Book not found.";
        if (book.getQuantity() < quantity)   return "Not enough stock. Available: " + book.getQuantity();

        // 3. Reduce stock in DB
        boolean reduced = bookService.reduceQuantity(bookId, quantity);
        if (!reduced) return "Failed to update stock. Try again.";

        // 4. Record the transaction
        double total = book.getPrice() * quantity;
        Transaction t = new Transaction(userId, bookId, quantity, total);
        boolean saved = transactionDAO.addTransaction(t);
        if (!saved) {
            // Rollback stock (best-effort)
            bookService.reduceQuantity(bookId, -quantity);
            return "Failed to record transaction.";
        }

        return "SUCCESS";
    }

    // ── Get history for one user ──────────────────────────────────
    public ArrayList<Transaction> getUserTransactions(int userId) {
        return transactionDAO.getTransactionsByUser(userId);
    }

    // ── Admin: get all transactions ───────────────────────────────
    public ArrayList<Transaction> getAllTransactions() {
        return transactionDAO.getAllTransactions();
    }
}
