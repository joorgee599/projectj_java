-- V10: Add unique constraint to products.code to enforce uniqueness at the database level
ALTER TABLE products ADD CONSTRAINT uq_products_code UNIQUE (code);
