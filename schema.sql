-- Ndagani Agrovet POS System - Database Schema and Seed Data
-- Repeatable script for MySQL 8.x

CREATE DATABASE IF NOT EXISTS ndagani_pos;
USE ndagani_pos;

-- A. Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('CASHIER', 'SUPERVISOR', 'ADMIN') NOT NULL
);

-- B. Products table
CREATE TABLE IF NOT EXISTS products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(40) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL,
    reorder_level INT NOT NULL
);

-- C. Sales table
CREATE TABLE IF NOT EXISTS sales (
    sale_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    sale_time DATETIME NOT NULL,
    payment_method ENUM('CASH', 'MPESA') NOT NULL,
    mpesa_code VARCHAR(10) NOT NULL DEFAULT '',
    total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- D. Sale items table
CREATE TABLE IF NOT EXISTS sale_items (
    sale_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (sale_id, product_id),
    FOREIGN KEY (sale_id) REFERENCES sales(sale_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Seed users (PBKDF2WithHmacSHA256 salted hashes)
-- cashier1    / cashier123  (CASHIER)
-- supervisor1 / super123    (SUPERVISOR)
-- admin1      / admin123    (ADMIN)
INSERT IGNORE INTO users (user_id, username, password_hash, role) VALUES
(1, 'cashier1', '65536:Oi/48s7EImAVsBEOKZGNhw==:cDvrmtrFzVoIWXOc5pjUp6zT2PAOSYyPgYuT87iPHwQ=', 'CASHIER'),
(2, 'supervisor1', '65536:8+fTEfgujqIi3Jkz7EZ9Cg==:z/8w37dFcZCwXTPsQ7HlmszkQRiBluwRSVwzcxflAIw=', 'SUPERVISOR'),
(3, 'admin1', '65536:mldtK0TX2tEApMhjxaBpTQ==:JdqEJP2aEl5wkc0BJodSSgAB5U/8XZ/k5QbUvDChefk=', 'ADMIN');

-- Seed agrovet products (16 products across 4 categories, prices in KES)
INSERT IGNORE INTO products (product_id, name, category, unit_price, stock, reorder_level) VALUES
(1,  'DAP Fertiliser 50kg',          'Fertiliser',       3650.00,  4, 10),
(2,  'CAN Fertiliser 50kg',          'Fertiliser',       3100.00, 25,  8),
(3,  'NPK 17-17-17 Fertiliser 50kg', 'Fertiliser',       3450.00, 18,  6),
(4,  'Urea Fertiliser 50kg',         'Fertiliser',       3300.00, 15,  5),
(5,  'Hybrid Maize Seeds H614 2kg',  'Seeds',             680.00, 40, 10),
(6,  'Certified Bean Seeds KK8 2kg', 'Seeds',             550.00, 32,  8),
(7,  'Tomato Seeds Rio Grande 25g',  'Seeds',             320.00, 22,  6),
(8,  'Sukuma Wiki Seeds 50g',        'Seeds',             180.00, 50, 12),
(9,  'High Yield Dairy Meal 70kg',   'Animal Feeds',     3250.00, 20,  5),
(10, 'Layers Mash Poultry Feed 70kg','Animal Feeds',     3400.00, 16,  5),
(11, 'Chick Mash Poultry Feed 50kg', 'Animal Feeds',     2850.00, 14,  4),
(12, 'Mineral Salt Lick Block 2kg',  'Animal Feeds',      260.00, 35, 10),
(13, 'Albendazole Dewormer 1L',      'Veterinary Drugs', 1450.00, 12,  4),
(14, 'Oxytetracycline 20% Inj 100ml','Veterinary Drugs',  650.00, 18,  5),
(15, 'Triatix Acaricide Dip 100ml',  'Veterinary Drugs',  420.00, 24,  6),
(16, 'Multivitamin Livestock Boost', 'Veterinary Drugs',  580.00, 10,  4);
