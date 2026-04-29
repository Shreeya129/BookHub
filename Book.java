package model;

/**
 * Model class representing a book in the catalog.
 * Demonstrates: Encapsulation (private fields + getters/setters)
 */
public class Book {

    private int    id;
    private String title;
    private String author;
    private double price;
    private int    quantity;

    // ── Constructors ────────────────────────────────────────────
    public Book() {}

    public Book(String title, String author, double price, int quantity) {
        this.title    = title;
        this.author   = author;
        this.price    = price;
        this.quantity = quantity;
    }

    public Book(int id, String title, String author, double price, int quantity) {
        this.id       = id;
        this.title    = title;
        this.author   = author;
        this.price    = price;
        this.quantity = quantity;
    }

    // ── Getters ─────────────────────────────────────────────────
    public int    getId()       { return id;       }
    public String getTitle()    { return title;    }
    public String getAuthor()   { return author;   }
    public double getPrice()    { return price;    }
    public int    getQuantity() { return quantity; }

    // ── Setters ─────────────────────────────────────────────────
    public void setId(int id)             { this.id       = id;       }
    public void setTitle(String title)    { this.title    = title;    }
    public void setAuthor(String author)  { this.author   = author;   }
    public void setPrice(double price)    { this.price    = price;    }
    public void setQuantity(int qty)      { this.quantity = qty;      }

    public boolean isAvailable() { return quantity > 0; }

    @Override
    public String toString() {
        return String.format("Book[id=%d, title='%s', author='%s', price=%.2f, qty=%d]",
                             id, title, author, price, quantity);
    }
}
