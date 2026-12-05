# Ndagani Agrovet Point-of-Sale System

Desktop POS, Back-Office, and Head-Office synchronization system for **Ndagani Agrovet** (Ndagani market & Chuka town), built with Java 17+, JavaFX, Java Swing, Java RMI, and MySQL (JDBC).

---

## 1. System Architecture

```mermaid
flowchart LR
    FX["JavaFX POS Client\n(MainApp)"] -->|"JDBC / DAO"| DB[("MySQL 8\nndagani_pos")]
    SW["Swing Back-Office\n(BackOfficeApp)"] -->|"JDBC / DAO"| DB
    FX <-->|"Java RMI (port 1099)\nPriceUpdate & Daily Total"| RMI["RMI Head-Office Server\n(HeadOfficeServer)"]
```

- **JavaFX POS Client (`MainApp`):** Login with PBKDF2 & 30-second lockout, role-based menus, MVVM product search & cart, Cash/M-Pesa checkout, and background RMI sync.
- **Swing Back-Office (`BackOfficeApp`):** Standalone `JFrame` (`GridBagLayout` inside `BorderLayout`) for product CRUD, custom `JTable` renderer (`KES 1,250.00` + red low-stock highlighting), and `SwingWorker` daily sales report.
- **RMI Head-Office Server (`HeadOfficeServer`):** Registers `HeadOfficeService` on port `1099` to supply immutable `PriceUpdate` objects and receive daily branch sales totals.
- **Shared MySQL Database (`ndagani_pos`):** Stores `users`, `products`, `sales`, and `sale_items`.

---

## 2. Setup Instructions

1. **Start MySQL Server 8.x** on `localhost:3306`.
2. **Create the database and seed data:**
   ```powershell
   mysql -u root -p < schema.sql
   ```
3. **Configure database credentials:**
   Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set your MySQL username and password:
   ```properties
   db.url=jdbc:mysql://localhost:3306/ndagani_pos?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Nairobi
   db.username=root
   db.password=YOUR_MYSQL_PASSWORD
   db.driver=com.mysql.cj.jdbc.Driver
   ```
4. **Build the project:**
   Open `d:\school\ACSC 332\ndagani_agrovet` as a Maven project in Apache NetBeans (or run `mvn compile` if Maven is on your `PATH`).

---

## 3. Running the Three Programs

1. **RMI Head-Office Server:** Run `com.ndaganiagrovet.pos.rmi.HeadOfficeServer` (listens on port `1099`).
2. **JavaFX POS Client:** Run `com.ndaganiagrovet.pos.MainApp` (or `mvn javafx:run`).
3. **Swing Back-Office:** Run `com.ndaganiagrovet.pos.backoffice.BackOfficeApp` (or open it from the POS **Administration → Open Back-Office** menu as a Supervisor/Admin).

### Seed User Accounts

| Username      | Password     | Role         |
|---------------|--------------|--------------|
| `cashier1`    | `cashier123` | `CASHIER`    |
| `supervisor1` | `super123`   | `SUPERVISOR` |
| `admin1`      | `admin123`   | `ADMIN`      |

---

## 4. Plain JDBC vs. ORM (Hibernate / JPA)

For this system, **plain JDBC with the DAO pattern is a better fit than an ORM framework such as Hibernate or JPA**:

1. **Small, Stable Schema:** The database has only four tables (`users`, `products`, `sales`, `sale_items`). Writing explicit `PreparedStatement` queries is straightforward, easy to inspect, and avoids ORM configuration overhead (entity mappings, persistence units, proxy generation, and lazy-loading pitfalls).
2. **Explicit Transaction & Row-Locking Control:** The core `saveSale()` operation requires strict all-or-nothing behaviour with row-level locking (`SELECT ... FOR UPDATE` and `UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?`) to prevent negative stock. Plain JDBC makes transaction boundaries (`setAutoCommit(false)`, `commit()`, `rollback()`) completely transparent.
3. **Desktop Startup & Lightweight Footprint:** Both the JavaFX POS client and the Swing Back-Office run as desktop applications where fast startup and low memory usage matter. Adding Hibernate/JPA would introduce heavy dependencies and slower startup without meaningful productivity gains.
4. **When an ORM Would Make Sense:** If Ndagani Agrovet later expanded to dozens of interconnected tables (suppliers, purchase orders, multi-branch stock transfers, tax rules), JPA/Hibernate would reduce boilerplate CRUD code and help manage complex object graphs.
