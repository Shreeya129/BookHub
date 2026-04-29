package model;

import java.time.LocalDateTime;

/**
 * Model class representing a purchase transaction.
 */
public class Transaction {

    private int           id;
    private int           userId;
    private int           bookId;
    private int           quantity;
    private double        total;
    private LocalDateTime date;

    // Extra fields for display (joined from other tables)
    private String bookTitle;
    private String userName;

    // ── Constructors ────────────────────────────────────────────
    public Transaction() {}

    public Transaction(int userId, int bookId, int quantity, double total) {
        this.userId   = userId;
        this.bookId   = bookId;
        this.quantity = quantity;
        this.total    = total;
        this.date     = LocalDateTime.now();
    }

    // ── Getters ─────────────────────────────────────────────────
    public int           getId()        { return id;        }
    public int           getUserId()    { return userId;    }
    public int           getBookId()    { return bookId;    }
    public int           getQuantity()  { return quantity;  }
    public double        getTotal()     { return total;     }
    public LocalDateTime getDate()      { return date;      }
    public String        getBookTitle() { return bookTitle; }
    public String        getUserName()  { return userName;  }

    // ── Setters ─────────────────────────────────────────────────
    public void setId(int id)                 { this.id        = id;        }
    public void setUserId(int userId)         { this.userId    = userId;    }
    public void setBookId(int bookId)         { this.bookId    = bookId;    }
    public void setQuantity(int qty)          { this.quantity  = qty;       }
    public void setTotal(double total)        { this.total     = total;     }
    public void setDate(LocalDateTime date)   { this.date      = date;      }
    public void setBookTitle(String title)    { this.bookTitle = title;     }
    public void setUserName(String name)      { this.userName  = name;      }

    @Override
    public String toString() {
        return String.format("Transaction[id=%d, book='%s', qty=%d, total=%.2f, date=%s]",
                             id, bookTitle, quantity, total, date);
    }
}
