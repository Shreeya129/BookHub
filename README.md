# BookHub# 📚 BookHub — Desktop Book Management System

**Core Java · OOP · JDBC · MySQL · Java Swing**

---

## 🗂 Project Structure

```
bookhub/
├── Main.java                    ← Entry point
├── database_setup.sql           ← Run this first in MySQL
│
├── model/
│   ├── User.java                ← Encapsulation demo
│   ├── Book.java
│   └── Transaction.java
│
├── dao/
│   ├── UserDAO.java             ← JDBC: INSERT, SELECT
│   ├── BookDAO.java             ← JDBC: INSERT, SELECT, UPDATE, DELETE
│   └── TransactionDAO.java      ← JDBC: INSERT, SELECT with JOINs
│
├── service/
│   ├── UserService.java         ← Business logic / Abstraction
│   ├── BookService.java
│   └── TransactionService.java  ← Coordinates buy flow
│
├── ui/
│   ├── LoginUI.java             ← Swing: Login + Register screen
│   └── DashboardUI.java         ← Swing: Full dashboard
│
└── util/
    └── DBConnection.java        ← Singleton JDBC connection
```

---

## ⚡ Quick Setup (5 Steps)

### Step 1 — MySQL Setup
```sql
-- In MySQL Workbench or CLI:
source /path/to/database_setup.sql
```

### Step 2 — Update Credentials
Open `util/DBConnection.java` and set:
```java
private static final String USER     = "root";        // your MySQL username
private static final String PASSWORD = "yourpassword"; // your MySQL password
```

### Step 3 — Download MySQL Connector
Download `mysql-connector-j-x.x.x.jar` from:
https://dev.mysql.com/downloads/connector/j/

### Step 4 — Compile
```bash
# Windows (from bookhub/ folder)
javac -cp .;mysql-connector-j.jar model\*.java util\*.java dao\*.java service\*.java ui\*.java Main.java

# Linux / Mac
javac -cp .:mysql-connector-j.jar $(find . -name "*.java")
```

### Step 5 — Run
```bash
# Windows
java -cp .;mysql-connector-j.jar Main

# Linux / Mac
java -cp .:mysql-connector-j.jar Main
```

---

## 🔐 Default Login
| Role  | Email                | Password |
|-------|----------------------|----------|
| Admin | admin@bookhub.com    | admin123 |
| User  | (register yourself)  | any 4+   |

---

## ✅ Features

### User Features
- Register new account
- Login with email + password
- View all books in catalog (sortable table)
- Search books by Title or Author
- Buy a book (with quantity selection)
- View personal purchase history

### Admin Features
- All user features
- Add new books to catalog
- Edit existing book details
- Delete books from catalog
- View ALL user transactions

---

## 🎓 Core Java Concepts Demonstrated

| Concept | Where |
|---|---|
| Classes & Objects | All model classes |
| Encapsulation | `User.java`, `Book.java`, `Transaction.java` |
| Abstraction | Service layer separates logic from DAO |
| Collections (ArrayList) | All DAO `getAll*()` methods |
| Exception Handling | Every DAO method uses try-catch |
| PreparedStatement | Every SQL query in DAO layer |
| INSERT / SELECT / UPDATE / DELETE | `BookDAO.java` |
| Foreign Keys | `transactions` table references users + books |

---

## 🔄 Data Flow

```
Button Click (UI)
      ↓
Service Method (validate + business logic)
      ↓
DAO Method (PreparedStatement → MySQL)
      ↓
ResultSet → Model Object
      ↓
Return to UI → Update JTable
```

---

## 🛠 Troubleshooting

**"MySQL JDBC Driver not found"** → Add the connector JAR to classpath  
**"Access denied for user"** → Check username/password in `DBConnection.java`  
**"Table doesn't exist"** → Run `database_setup.sql` in MySQL first  
**Blank table in UI** → Confirm `bookhub_db` has data (check with `SELECT * FROM books;`)
