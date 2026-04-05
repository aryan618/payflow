-- Seed data for Payment System
-- Only runs if the customers table is empty

INSERT INTO customers (name, email, phone, balance, created_at, updated_at)
SELECT 'Aryan Sharma', 'aryan@example.com', '+91-9876543210', 10000.00, NOW(), NOW()
FROM dual WHERE NOT EXISTS (SELECT 1 FROM customers WHERE email = 'aryan@example.com');

INSERT INTO customers (name, email, phone, balance, created_at, updated_at)
SELECT 'Priya Patel', 'priya@example.com', '+91-9876543211', 15000.00, NOW(), NOW()
FROM dual WHERE NOT EXISTS (SELECT 1 FROM customers WHERE email = 'priya@example.com');

INSERT INTO customers (name, email, phone, balance, created_at, updated_at)
SELECT 'Rahul Kumar', 'rahul@example.com', '+91-9876543212', 8500.00, NOW(), NOW()
FROM dual WHERE NOT EXISTS (SELECT 1 FROM customers WHERE email = 'rahul@example.com');

INSERT INTO customers (name, email, phone, balance, created_at, updated_at)
SELECT 'Sneha Gupta', 'sneha@example.com', '+91-9876543213', 20000.00, NOW(), NOW()
FROM dual WHERE NOT EXISTS (SELECT 1 FROM customers WHERE email = 'sneha@example.com');

INSERT INTO customers (name, email, phone, balance, created_at, updated_at)
SELECT 'Vikram Singh', 'vikram@example.com', '+91-9876543214', 12000.00, NOW(), NOW()
FROM dual WHERE NOT EXISTS (SELECT 1 FROM customers WHERE email = 'vikram@example.com');
