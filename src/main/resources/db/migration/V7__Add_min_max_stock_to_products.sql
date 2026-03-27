-- V7: Add min_stock and max_stock columns to products table
ALTER TABLE products ADD COLUMN IF NOT EXISTS min_stock INT NULL DEFAULT 0;
ALTER TABLE products ADD COLUMN IF NOT EXISTS max_stock INT NULL DEFAULT NULL;
