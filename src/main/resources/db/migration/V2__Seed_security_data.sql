-- V2: Seed Security Data (Initial Roles and Permissions)

-- 1. Insert Roles
INSERT INTO auth_roles (name, description) VALUES 
('ADMIN', 'System Administrator with full access'),
('USER', 'Standard User with limited access');

-- 2. Insert Permissions
INSERT INTO auth_permissions (name, description) VALUES 
('READ_PRODUCTS', 'Permission to view product details'),
('WRITE_PRODUCTS', 'Permission to create or modify products'),
('MANAGE_USERS', 'Permission to manage system users'),
('DELETE_PRODUCTS', 'Permission to remove products');

-- 3. Associate Roles with Permissions
-- Assuming IDs range from 1 to 4 based on insert order

-- ADMIN gets all permissions
INSERT INTO auth_role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM auth_roles r, auth_permissions p WHERE r.name = 'ADMIN';

-- USER gets only READ_PRODUCTS
INSERT INTO auth_role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM auth_roles r, auth_permissions p WHERE r.name = 'USER' AND p.name = 'READ_PRODUCTS';
