

CREATE DATABASE IF NOT EXISTS pharmago;

USE pharmago;

-- Worker and admin accounts
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN', 'WORKER') NOT NULL DEFAULT 'WORKER',
    active        TINYINT(1)   NOT NULL DEFAULT 1,
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Medicine catalog and stock
CREATE TABLE medicines (
    medicine_id   INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(150) NOT NULL,
    category      VARCHAR(80)  NOT NULL,
    manufacturer  VARCHAR(120),
    unit_price    DECIMAL(10, 2) NOT NULL,
    stock_qty     INT NOT NULL DEFAULT 0,
    expiry_date   DATE,
    description   VARCHAR(255),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_price CHECK (unit_price >= 0),
    CONSTRAINT chk_stock CHECK (stock_qty >= 0)
);

-- Sales invoices
CREATE TABLE invoices (
    invoice_id     INT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(30) NOT NULL UNIQUE,
    invoice_date   DATETIME    NOT NULL,
    worker_id      INT         NOT NULL,
    total_amount   DECIMAL(12, 2) NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (worker_id) REFERENCES users(user_id)
);

-- Line items per invoice
CREATE TABLE invoice_items (
    item_id      INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id   INT NOT NULL,
    medicine_id  INT NOT NULL,
    medicine_name VARCHAR(150) NOT NULL,
    quantity     INT NOT NULL,
    unit_price   DECIMAL(10, 2) NOT NULL,
    line_total   DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id) ON DELETE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id),
    CONSTRAINT chk_qty CHECK (quantity > 0)
);

CREATE INDEX idx_medicines_name ON medicines(name);
CREATE INDEX idx_invoices_date ON invoices(invoice_date);
CREATE INDEX idx_invoice_items_invoice ON invoice_items(invoice_id);
