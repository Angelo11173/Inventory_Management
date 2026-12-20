-- 1. Create the inventory_db database (matches DBConnection.java)
DROP DATABASE IF EXISTS inventory_db;
CREATE DATABASE inventory_db;
USE inventory_db;

-- 2. Users Table (matches separate Admin & Staff Loginform.java)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Staff') NOT NULL
);

-- 3. Categories Table (matches CategoriesPanel.java)
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- 4. Suppliers Table (matches SuppliersPanel.java)
CREATE TABLE suppliers (
    supplier_id INT AUTO_INCREMENT PRIMARY KEY,
    supplier_name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    address VARCHAR(255)
);

-- 5. Products Table (matches Productpanel.java & InventoryReportsPanel.java)
CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category_id INT,
    supplier_id INT,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id) ON DELETE SET NULL
);

-- 6. Stock Transactions Table (matches StockTransactionsPanel.java)
CREATE TABLE stock_transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    transaction_type ENUM('STOCK-IN', 'STOCK-OUT') NOT NULL,
    quantity INT NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remarks VARCHAR(255),
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- 7. Sample Admin and Staff Accounts for Login
INSERT INTO users (full_name, username, password, role) VALUES 
('System Admin', 'admin', 'admin123', 'Admin'),
('Store Staff', 'staff', 'staff123', 'Staff');

-- 8. Sample Initial Data to populate tables and dropdowns
INSERT INTO categories (category_name, description) VALUES 
('Beverages', 'Drinks, bottled water, and juices'), 
('Snacks', 'Chips, biscuits, and candies'),
('Canned Goods', 'Sardines, corned beef, and tuna');

INSERT INTO suppliers (supplier_name, contact_person, phone, address) VALUES 
('ABC Trading', 'Juan Dela Cruz', '09123456789', 'Lopez Jaena, Misamis Occidental'),
('MisOcc Wholesale', 'Maria Santos', '09987654321', 'Oroquieta City');

INSERT INTO products (product_name, category_id, supplier_id, price, stock_quantity) VALUES 
('Mineral Water 500ml', 1, 1, 15.00, 50),
('Potato Chips', 2, 2, 25.00, 30),
('Sardines Red', 3, 1, 24.50, 4);