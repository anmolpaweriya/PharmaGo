# PharmaGo — Pharmacy Inventory & Billing System

A **college mini project** desktop application built with **Java Swing**, **JDBC**, and **MySQL**. It supports two roles — **Admin** and **Worker** — for managing medicines, inventory, worker accounts, and sales billing.

## Features

### Admin
- Add, update, delete, and search medicines
- Manage inventory stock
- Manage worker accounts (add, update, deactivate, reset password, delete)
- View sales history and print invoices

### Worker
- Search medicines
- Add items to cart and generate bills
- Print invoices
- Stock is reduced automatically after checkout

### Invoice includes
- Invoice number (auto-generated, e.g. `INV-20260518-0001`)
- Date and time
- Medicine name, quantity, unit price, line total
- Grand total amount

## Tech stack
| Layer | Technology |
|-------|------------|
| GUI | Java Swing |
| Database | MySQL 8.x |
| Connectivity | JDBC |
| Architecture | Layered (UI → Service → DAO → DB) |

## Project structure

```
pharmago/
├── config/db.properties      # JDBC settings
├── database/
│   ├── schema.sql            # Tables
│   └── sample_data.sql       # Demo users & medicines
├── lib/                      # MySQL Connector/J JAR
├── src/com/pharmago/
│   ├── PharmaGoApp.java      # Main class
│   ├── model/                # Entity classes
│   ├── database/             # DAO + DBConnection
│   ├── service/              # Business logic
│   ├── util/                 # Helpers
│   └── ui/                   # Swing screens
├── run.sh                    # Compile & run script
└── README.md
```

## Prerequisites

1. **JDK 17+** (or JDK 11+)
2. **MySQL Server 8.x**
3. **MySQL Connector/J** JAR in `lib/` folder

## Setup instructions

### 1. Install MySQL and create database

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```

### 2. Configure JDBC connection

Edit `config/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/pharmago?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=your_mysql_password
```

### 3. Add MySQL JDBC driver

Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and copy the JAR file into the `lib/` directory (e.g. `lib/mysql-connector-j-8.3.0.jar`).

### 4. Build and run

```bash
chmod +x run.sh
./run.sh
```

**Manual compile/run:**

```bash
javac -encoding UTF-8 -cp "lib/mysql-connector-j-8.3.0.jar" -d out $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-8.3.0.jar" com.pharmago.PharmaGoApp
```

On Windows, use `;` instead of `:` in the classpath.

## Default login credentials

| Role   | Username | Password   |
|--------|----------|------------|
| Admin  | admin    | admin123   |
| Worker | worker1  | worker123  |
| Worker | worker2  | worker123  |

Passwords are stored as **SHA-256** hashes (see `PasswordUtils`).

## OOP & design notes

- **Models**: `Medicine`, `User`, `Invoice`, `CartItem`
- **DAO**: `MedicineDAO`, `UserDAO`, `InvoiceDAO`, `DBConnection`
- **Services**: `MedicineService`, `InvoiceService`, `AuthService`, etc.
- **UI**: Separate frames and panels per role/feature
- **Validation**: `ValidationUtils` for form checks
- **Transactions**: Checkout uses JDBC transaction to save invoice and reduce stock atomically

## Screenshots workflow (for viva/demo)

1. Login as **admin** → add/edit medicines, update stock, add worker
2. Logout → login as **worker1** → search medicine → add to cart → **Generate Bill**
3. **Print Invoice** from worker or view **Sales History** as admin

## Troubleshooting

| Problem | Solution |
|---------|----------|
| Database connection failed | Check MySQL is running, database exists, and `db.properties` is correct |
| ClassNotFoundException (driver) | Place Connector/J JAR in `lib/` |
| Login fails | Re-run `sample_data.sql` or verify password hashes |
| Insufficient stock on checkout | Refresh medicine list; stock may have changed |

## Academic use

This project is intentionally simple — no Spring Boot, Hibernate, or enterprise frameworks — suitable for **CAP477 / college submission** and viva explanation of JDBC, Swing, and layered architecture.

## Author

PharmaGo — College Mini Project (Java Desktop Application)
