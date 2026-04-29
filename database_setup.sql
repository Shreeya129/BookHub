-- ============================================================
--  BookHub Database Setup Script
--  Run this in MySQL before launching the application
-- ============================================================

CREATE DATABASE IF NOT EXISTS bookhub_db;
USE bookhub_db;

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id       INT          PRIMARY KEY AUTO_INCREMENT,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER'
);

-- ── Books ─────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS books (
    id       INT            PRIMARY KEY AUTO_INCREMENT,
    title    VARCHAR(200)   NOT NULL,
    author   VARCHAR(150)   NOT NULL,
    price    DECIMAL(10, 2) NOT NULL,
    quantity INT            NOT NULL DEFAULT 0
);

-- ── Transactions ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS transactions (
    id         INT  PRIMARY KEY AUTO_INCREMENT,
    user_id    INT  NOT NULL,
    book_id    INT  NOT NULL,
    quantity   INT  NOT NULL DEFAULT 1,
    total      DECIMAL(10, 2) NOT NULL,
    date       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)  ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id)  ON DELETE CASCADE
);

-- ── Seed Data ─────────────────────────────────────────────────
-- Default admin  (password: admin123)
INSERT IGNORE INTO users (name, email, password, role) VALUES
    ('Admin', 'admin@bookhub.com', 'admin123', 'ADMIN');

-- Sample books
INSERT IGNORE INTO books (title, author, price, quantity) VALUES
    ('Clean Code',                    'Robert C. Martin',  699.00, 10),
    ('The Pragmatic Programmer',      'Andrew Hunt',       799.00,  8),
    ('Head First Java',               'Kathy Sierra',      549.00, 15),
    ('Effective Java',                'Joshua Bloch',      649.00,  6),
    ('Design Patterns',               'Gang of Four',      899.00,  5),
    ('Introduction to Algorithms',    'CLRS',              999.00,  4),
    ('You Don''t Know JS',            'Kyle Simpson',      399.00, 12),
    ('The Mythical Man-Month',        'Fred Brooks',       499.00,  7);
