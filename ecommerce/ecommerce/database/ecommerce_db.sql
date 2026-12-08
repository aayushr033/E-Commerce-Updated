CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;
CREATE TABLE users(id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(150) NOT NULL UNIQUE,
 password_hash VARCHAR(72) NOT NULL, role ENUM('ADMIN','SELLER','BUYER') NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, INDEX(name));
CREATE TABLE addresses(id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, line VARCHAR(255) NOT NULL,
 city VARCHAR(100) NOT NULL, postal_code VARCHAR(20) NOT NULL,
 FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE);
CREATE TABLE products(id INT AUTO_INCREMENT PRIMARY KEY, seller_id INT NOT NULL, name VARCHAR(150) NOT NULL,
 description TEXT NOT NULL, category VARCHAR(60) NOT NULL, price DECIMAL(10,2) NOT NULL CHECK(price>0),
 active BOOLEAN NOT NULL DEFAULT TRUE, FOREIGN KEY(seller_id) REFERENCES users(id), INDEX(name), INDEX(category));
CREATE TABLE inventory(product_id INT PRIMARY KEY, quantity INT NOT NULL CHECK(quantity>=0),
 low_stock_threshold INT NOT NULL DEFAULT 5, FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE CASCADE);
CREATE TABLE orders(id INT AUTO_INCREMENT PRIMARY KEY, buyer_id INT NOT NULL, request_token CHAR(36) NOT NULL UNIQUE,
 shipping_address VARCHAR(400) NOT NULL, total DECIMAL(12,2) NOT NULL,
 status ENUM('PENDING','ACCEPTED','PROCESSING','SHIPPED','DELIVERED','CANCELLED') NOT NULL DEFAULT 'PENDING',
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(buyer_id) REFERENCES users(id), INDEX(status));
CREATE TABLE order_items(id INT AUTO_INCREMENT PRIMARY KEY, order_id INT NOT NULL, product_id INT NOT NULL,
 seller_id INT NOT NULL, quantity INT NOT NULL CHECK(quantity>0), unit_price DECIMAL(10,2) NOT NULL,
 status ENUM('PENDING','ACCEPTED','PROCESSING','SHIPPED','DELIVERED','CANCELLED') NOT NULL DEFAULT 'PENDING',
 UNIQUE(order_id,product_id), FOREIGN KEY(order_id) REFERENCES orders(id),
 FOREIGN KEY(product_id) REFERENCES products(id), FOREIGN KEY(seller_id) REFERENCES users(id));
CREATE TABLE cart(buyer_id INT NOT NULL, product_id INT NOT NULL, quantity INT NOT NULL CHECK(quantity>0),
 PRIMARY KEY(buyer_id,product_id), FOREIGN KEY(buyer_id) REFERENCES users(id) ON DELETE CASCADE,
 FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE CASCADE);
CREATE TABLE wishlist(buyer_id INT NOT NULL, product_id INT NOT NULL, PRIMARY KEY(buyer_id,product_id),
 FOREIGN KEY(buyer_id) REFERENCES users(id) ON DELETE CASCADE,
 FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE CASCADE);
CREATE TABLE activity_logs(id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NULL, action VARCHAR(50) NOT NULL,
 details VARCHAR(255) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE SET NULL, INDEX(created_at));
-- Sample data. The demo seller has an unusable password on purpose.
INSERT INTO users(id,name,email,password_hash,role) VALUES(1,'Demo Seller','seller@example.com','!','SELLER');
INSERT INTO products(id,seller_id,name,description,category,price) VALUES
 (1,1,'Wireless Mouse','2.4 GHz mouse','Electronics',599),(2,1,'Notebook','200 ruled pages','Stationery',90);
INSERT INTO inventory(product_id,quantity) VALUES(1,25),(2,100);
