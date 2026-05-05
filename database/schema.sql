CREATE DATABASE IF NOT EXISTS hospital_pharmacy;
USE hospital_pharmacy;

CREATE TABLE IF NOT EXISTS medicines (
    medicine_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(30) NOT NULL,
    strength VARCHAR(30) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL
);

INSERT INTO medicines (medicine_id, name, category, strength, price, stock_quantity)
VALUES
('M001', 'Paracetamol', 'Tablet', '500mg', 15.00, 30),
('M002', 'Cough Syrup', 'Syrup', '100ml', 80.00, 4),
('M003', 'Amoxicillin', 'Tablet', '250mg', 120.00, 10),
('M004', 'Insulin', 'Injection', '10ml', 450.00, 8)
ON DUPLICATE KEY UPDATE
    category = VALUES(category),
    strength = VALUES(strength),
    price = VALUES(price),
    stock_quantity = VALUES(stock_quantity);
