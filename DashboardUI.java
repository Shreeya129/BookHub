package ui;

import model.Book;
import model.Transaction;
import model.User;
import service.BookService;
import service.TransactionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;

/**
 * Main dashboard window — shown after successful login.
 * Hosts: Book catalog, Search, Admin CRUD, Transaction history.
 */
public class DashboardUI extends JFrame {

    // ── Palette ───────────────────────────────────────────────────
    private static final Color BG       = new Color(15, 20, 40);
    private static final Color SIDEBAR  = new Color(20, 28, 55);
    private static final Color CARD     = new Color(25, 32, 60);
    private static final Color ACCENT   = new Color(99, 179, 237);
    private static final Color ACCENT2  = new Color(154, 230, 180);
    private static final Color DANGER   = new Color(252, 129, 129);
    private static final Color TEXT     = new Color(226, 232, 240);
    private static final Color SUBTEXT  = new Color(113, 128, 150);
    private static final Color FIELD_BG = new Color(45, 55, 72);
    private static final Color BORDER   = new Color(74, 85, 104);
    private static final Color TBL_ALT  = new Color(30, 40, 70);

    private final User               currentUser;
    private final BookService        bookService        = new BookService();
    private final TransactionService transactionService = new TransactionService();

    // Main content area
    private JPanel contentArea;

    public DashboardUI(User user) {
        this.currentUser = user;
        setTitle("BookHub — " + user.getName() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 580));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildSidebar(),     BorderLayout.WEST);
        root.add(buildContentArea(), BorderLayout.CENTER);

        setContentPane(root);
        showBooksPanel();      // default view
        setVisible(true);
    }

    // ── Sidebar ───────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(SIDEBAR);
        side.setPreferredSize(new Dimension(210, 0));
        side.setBorder(new EmptyBorder(24, 16, 24, 16));

        // Logo
        JLabel logo = new JLabel("📚 BookHub");
        logo.setFont(new Font("Georgia", Font.BOLD, 22));
        logo.setForeground(ACCENT);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(logo);

        side.add(Box.createVerticalStrut(4));
        JLabel roleLabel = new JLabel(currentUser.isAdmin() ? "Administrator" : "Member");
        roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        roleLabel.setForeground(currentUser.isAdmin() ? ACCENT2 : SUBTEXT);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(roleLabel);

        side.add(Box.createVerticalStrut(30));
        side.add(sideLabel("CATALOG"));
        side.add(Box.createVerticalStrut(4));
        side.add(navBtn("📖  All Books",     () -> showBooksPanel()));
        side.add(Box.createVerticalStrut(4));
        side.add(navBtn("🔍  Search Books",  () -> showSearchPanel()));
        side.add(Box.createVerticalStrut(4));
        side.add(navBtn("🧾  My Purchases",  () -> showTransactionsPanel(false)));

        if (currentUser.isAdmin()) {
            side.add(Box.createVerticalStrut(24));
            side.add(sideLabel("ADMIN"));
            side.add(Box.createVerticalStrut(4));
            side.add(navBtn("➕  Add Book",       () -> showAddBookPanel()));
            side.add(Box.createVerticalStrut(4));
            side.add(navBtn("📊  All Transactions",() -> showTransactionsPanel(true)));
        }

        side.add(Box.createVerticalGlue());

        // User info
        side.add(separator());
        side.add(Box.createVerticalStrut(10));
        JLabel nameLabel = new JLabel("👤 " + currentUser.getName());
        nameLabel.setForeground(TEXT);
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(nameLabel);
        side.add(Box.createVerticalStrut(8));

        JButton logout = new JButton("Log Out");
        logout.setFont(new Font("SansSerif", Font.BOLD, 12));
        logout.setBackground(DANGER);
        logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> { dispose(); new LoginUI(); });
        side.add(logout);

        return side;
    }

    private JLabel sideLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setForeground(SUBTEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton navBtn(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setBackground(SIDEBAR);
        b.setForeground(TEXT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(CARD); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(SIDEBAR); }
        });
        b.addActionListener(e -> action.run());
        return b;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ── Content area ──────────────────────────────────────────────
    private JPanel buildContentArea() {
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG);
        return contentArea;
    }

    private void setContent(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ═════════════════════════════════════════════════════════════
    //  PANEL: All Books
    // ═════════════════════════════════════════════════════════════
    private void showBooksPanel() {
        JPanel p = panelWithPadding();

        // Header row
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(pageTitle("📖 Book Catalog"), BorderLayout.WEST);

        if (currentUser.isAdmin()) {
            JButton editBtn = accentButton("✏  Edit / Delete", ACCENT);
            editBtn.addActionListener(e -> showEditDeleteDialog());
            header.add(editBtn, BorderLayout.EAST);
        }
        p.add(header, BorderLayout.NORTH);

        ArrayList<Book> books = bookService.getAllBooks();
        JTable table = buildBookTable(books, true);
        JScrollPane scroll = styledScroll(table);
        p.add(scroll, BorderLayout.CENTER);

        // Buy button (users)
        if (!currentUser.isAdmin()) {
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
            btnRow.setOpaque(false);
            JButton buyBtn = accentButton("🛒  Buy Selected Book", ACCENT2);
            buyBtn.setForeground(BG);
            buyBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) { showMsg("Select a book first.", false); return; }
                int bookId = (int) table.getValueAt(row, 0);
                showBuyDialog(bookId);
                showBooksPanel();
            });
            btnRow.add(buyBtn);
            p.add(btnRow, BorderLayout.SOUTH);
        }

        setContent(p);
    }

    // ═════════════════════════════════════════════════════════════
    //  PANEL: Search
    // ═════════════════════════════════════════════════════════════
    private void showSearchPanel() {
        JPanel p = panelWithPadding();
        p.add(pageTitle("🔍 Search Books"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);

        JTextField searchField = new JTextField(20);
        styleInput(searchField);

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Title", "Author"});
        typeBox.setBackground(FIELD_BG);
        typeBox.setForeground(TEXT);
        typeBox.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JButton goBtn = accentButton("Search", ACCENT);

        controls.add(new JLabel("  ") {{ setPreferredSize(new Dimension(0,0)); }});
        controls.add(styledLabel("Keyword:"));
        controls.add(searchField);
        controls.add(styledLabel("  By:"));
        controls.add(typeBox);
        controls.add(goBtn);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Title", "Author", "Price (₹)", "Stock"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildStyledTable(model);
        JScrollPane scroll = styledScroll(table);

        goBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            String type    = (String) typeBox.getSelectedItem();
            ArrayList<Book> results = "Title".equals(type)
                    ? bookService.searchByTitle(keyword)
                    : bookService.searchByAuthor(keyword);
            model.setRowCount(0);
            for (Book b : results) {
                model.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(),
                    String.format("%.2f", b.getPrice()), b.getQuantity()
                });
            }
        });

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(controls, BorderLayout.NORTH);
        center.add(scroll,   BorderLayout.CENTER);

        p.add(center, BorderLayout.CENTER);
        setContent(p);
    }

    // ═════════════════════════════════════════════════════════════
    //  PANEL: Add Book (Admin)
    // ═════════════════════════════════════════════════════════════
    private void showAddBookPanel() {
        JPanel p = panelWithPadding();
        p.add(pageTitle("➕ Add New Book"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(8, 8, 8, 8);
        gbc.anchor  = GridBagConstraints.WEST;
        gbc.fill    = GridBagConstraints.HORIZONTAL;

        JTextField titleF  = styledTf();
        JTextField authorF = styledTf();
        JTextField priceF  = styledTf();
        JTextField qtyF    = styledTf();
        JLabel     msgL    = new JLabel(" ");
        msgL.setFont(new Font("SansSerif", Font.PLAIN, 13));

        String[] labels = {"Title", "Author", "Price (₹)", "Quantity"};
        JTextField[] fields = {titleF, authorF, priceF, qtyF};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            form.add(styledLabel(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            form.add(fields[i], gbc);
        }

        gbc.gridx = 1; gbc.gridy = labels.length;
        form.add(msgL, gbc);

        JButton addBtn = accentButton("Add Book", ACCENT2);
        addBtn.setForeground(BG);
        addBtn.setPreferredSize(new Dimension(150, 38));
        gbc.gridy++;
        form.add(addBtn, gbc);

        addBtn.addActionListener(e -> {
            try {
                String title  = titleF.getText().trim();
                String author = authorF.getText().trim();
                double price  = Double.parseDouble(priceF.getText().trim());
                int    qty    = Integer.parseInt(qtyF.getText().trim());

                boolean ok = bookService.addBook(title, author, price, qty);
                if (ok) {
                    msgL.setForeground(ACCENT2);
                    msgL.setText("✔ Book added successfully!");
                    titleF.setText(""); authorF.setText("");
                    priceF.setText(""); qtyF.setText("");
                } else {
                    msgL.setForeground(DANGER);
                    msgL.setText("✘ Failed to add book. Check inputs.");
                }
            } catch (NumberFormatException ex) {
                msgL.setForeground(DANGER);
                msgL.setText("✘ Price and quantity must be numbers.");
            }
        });

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrap.setOpaque(false);
        wrap.add(form);
        p.add(wrap, BorderLayout.CENTER);
        setContent(p);
    }

    // ═════════════════════════════════════════════════════════════
    //  PANEL: Transactions
    // ═════════════════════════════════════════════════════════════
    private void showTransactionsPanel(boolean adminView) {
        JPanel p = panelWithPadding();
        p.add(pageTitle(adminView ? "📊 All Transactions" : "🧾 My Purchases"), BorderLayout.NORTH);

        String[] cols = adminView
            ? new String[]{"ID", "User", "Book", "Qty", "Total (₹)", "Date"}
            : new String[]{"ID", "Book", "Qty", "Total (₹)", "Date"};

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        ArrayList<Transaction> list = adminView
            ? transactionService.getAllTransactions()
            : transactionService.getUserTransactions(currentUser.getId());

        for (Transaction t : list) {
            if (adminView) {
                model.addRow(new Object[]{
                    t.getId(), t.getUserName(), t.getBookTitle(),
                    t.getQuantity(), String.format("%.2f", t.getTotal()),
                    t.getDate().toString().replace("T", " ").substring(0, 19)
                });
            } else {
                model.addRow(new Object[]{
                    t.getId(), t.getBookTitle(),
                    t.getQuantity(), String.format("%.2f", t.getTotal()),
                    t.getDate().toString().replace("T", " ").substring(0, 19)
                });
            }
        }

        p.add(styledScroll(buildStyledTable(model)), BorderLayout.CENTER);

        JLabel summary = new JLabel(String.format("  %d record(s) found.", list.size()));
        summary.setForeground(SUBTEXT);
        summary.setFont(new Font("SansSerif", Font.PLAIN, 12));
        p.add(summary, BorderLayout.SOUTH);

        setContent(p);
    }

    // ═════════════════════════════════════════════════════════════
    //  DIALOG: Buy Book
    // ═════════════════════════════════════════════════════════════
    private void showBuyDialog(int bookId) {
        Book book = bookService.getBookById(bookId);
        if (book == null) { showMsg("Book not found.", false); return; }

        JDialog dialog = new JDialog(this, "Buy Book", true);
        dialog.setSize(380, 260);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(CARD);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CARD);
        p.setBorder(new EmptyBorder(24, 24, 24, 24));

        p.add(bold("📖 " + book.getTitle()));
        p.add(Box.createVerticalStrut(4));
        p.add(sub("by " + book.getAuthor()));
        p.add(sub(String.format("Price: ₹%.2f  |  Stock: %d", book.getPrice(), book.getQuantity())));
        p.add(Box.createVerticalStrut(14));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        row.add(styledLabel("Quantity:"));
        JTextField qtyField = styledTf();
        qtyField.setPreferredSize(new Dimension(80, 36));
        qtyField.setText("1");
        row.add(qtyField);
        p.add(row);

        JLabel msg = new JLabel(" ");
        msg.setFont(new Font("SansSerif", Font.PLAIN, 12));
        msg.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(Box.createVerticalStrut(10));
        p.add(msg);

        JButton btn = accentButton("Confirm Purchase", ACCENT2);
        btn.setForeground(BG);
        btn.addActionListener(e -> {
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                String result = transactionService.buyBook(currentUser.getId(), bookId, qty);
                if ("SUCCESS".equals(result)) {
                    msg.setForeground(ACCENT2);
                    msg.setText(String.format("✔ Purchased! Total: ₹%.2f", book.getPrice() * qty));
                    btn.setEnabled(false);
                } else {
                    msg.setForeground(DANGER);
                    msg.setText("✘ " + result);
                }
            } catch (NumberFormatException ex) {
                msg.setForeground(DANGER);
                msg.setText("✘ Enter a valid quantity.");
            }
        });
        p.add(btn);

        dialog.setContentPane(p);
        dialog.setVisible(true);
    }

    // ═════════════════════════════════════════════════════════════
    //  DIALOG: Edit / Delete Book (Admin)
    // ═════════════════════════════════════════════════════════════
    private void showEditDeleteDialog() {
        ArrayList<Book> books = bookService.getAllBooks();
        if (books.isEmpty()) { showMsg("No books in catalog.", false); return; }

        String[] titles = books.stream()
            .map(b -> "[" + b.getId() + "] " + b.getTitle())
            .toArray(String[]::new);

        String chosen = (String) JOptionPane.showInputDialog(
            this, "Select a book to edit or delete:", "Manage Book",
            JOptionPane.PLAIN_MESSAGE, null, titles, titles[0]);
        if (chosen == null) return;

        int bookId = Integer.parseInt(chosen.substring(1, chosen.indexOf(']')));
        Book book  = bookService.getBookById(bookId);
        if (book == null) return;

        String[] options = {"Edit", "Delete", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
            "What would you like to do with:\n" + book.getTitle(),
            "Manage Book", JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choice == 0) showEditDialog(book);
        if (choice == 1) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + book.getTitle() + "\"?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean ok = bookService.deleteBook(bookId);
                showMsg(ok ? "Book deleted." : "Delete failed.", ok);
                showBooksPanel();
            }
        }
    }

    private void showEditDialog(Book book) {
        JTextField titleF  = styledTf(); titleF.setText(book.getTitle());
        JTextField authorF = styledTf(); authorF.setText(book.getAuthor());
        JTextField priceF  = styledTf(); priceF.setText(String.valueOf(book.getPrice()));
        JTextField qtyF    = styledTf(); qtyF.setText(String.valueOf(book.getQuantity()));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBackground(CARD);
        form.add(styledLabel("Title:"));   form.add(titleF);
        form.add(styledLabel("Author:"));  form.add(authorF);
        form.add(styledLabel("Price ₹:")); form.add(priceF);
        form.add(styledLabel("Quantity:"));form.add(qtyF);

        int res = JOptionPane.showConfirmDialog(this, form, "Edit Book",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                boolean ok = bookService.updateBook(
                    book.getId(),
                    titleF.getText().trim(),
                    authorF.getText().trim(),
                    Double.parseDouble(priceF.getText().trim()),
                    Integer.parseInt(qtyF.getText().trim())
                );
                showMsg(ok ? "Book updated!" : "Update failed.", ok);
                showBooksPanel();
            } catch (NumberFormatException e) {
                showMsg("Invalid price or quantity.", false);
            }
        }
    }

    // ═════════════════════════════════════════════════════════════
    //  Shared Helpers
    // ═════════════════════════════════════════════════════════════
    private JTable buildBookTable(ArrayList<Book> books, boolean withBuy) {
        String[] cols = {"ID", "Title", "Author", "Price (₹)", "Stock"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Book b : books) {
            model.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(),
                String.format("%.2f", b.getPrice()), b.getQuantity()
            });
        }
        return buildStyledTable(model);
    }

    private JTable buildStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(CARD);
        t.setForeground(TEXT);
        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(BG);
        t.setGridColor(BORDER);
        t.setRowHeight(30);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setShowGrid(true);

        // Alternating row color via custom renderer
        t.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (!isSelected) setBackground(row % 2 == 0 ? CARD : TBL_ALT);
                setForeground(TEXT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        JTableHeader header = t.getTableHeader();
        header.setBackground(new Color(35, 45, 80));
        header.setForeground(ACCENT);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBorder(BorderFactory.createLineBorder(BORDER));

        t.setAutoCreateRowSorter(true);
        return t;
    }

    private JScrollPane styledScroll(JTable table) {
        JScrollPane s = new JScrollPane(table);
        s.setBorder(BorderFactory.createLineBorder(BORDER));
        s.getViewport().setBackground(CARD);
        s.setBackground(CARD);
        return s;
    }

    private JPanel panelWithPadding() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(28, 30, 28, 30));
        return p;
    }

    private JLabel pageTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Georgia", Font.BOLD, 22));
        l.setForeground(TEXT);
        l.setBorder(new EmptyBorder(0, 0, 10, 0));
        return l;
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(SUBTEXT);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return l;
    }

    private JLabel bold(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(new Font("SansSerif", Font.BOLD, 15));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel sub(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(SUBTEXT);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField styledTf() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    private void styleInput(JTextField f) {
        f.setBackground(FIELD_BG);
        f.setForeground(TEXT);
        f.setCaretColor(ACCENT);
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    private JButton accentButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(180, 36));
        return b;
    }

    private void showMsg(String msg, boolean success) {
        JOptionPane.showMessageDialog(this, msg, "BookHub",
            success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}
