CREATE DATABASE IF NOT EXISTS stockpilot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE stockpilot;
CREATE TABLE IF NOT EXISTS inventory_items (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  item_name VARCHAR(120) NOT NULL,
  category VARCHAR(80) NOT NULL,
  quantity INT NOT NULL DEFAULT 0,
  unit_price DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  min_stock INT NOT NULL DEFAULT 5,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_item_name (item_name),
  INDEX idx_low_stock (quantity, min_stock)
);
