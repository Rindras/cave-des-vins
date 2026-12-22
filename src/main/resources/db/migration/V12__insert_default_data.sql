-- Default permissions
INSERT INTO permissions (name, description, created_at, updated_at) VALUES
('PRODUCT_READ',           'View products and categories',     NOW(), NOW()),
('PRODUCT_CREATE',         'Create products and categories',   NOW(), NOW()),
('PRODUCT_UPDATE',         'Update products and categories',   NOW(), NOW()),
('SALE_CREATE',            'Create sales',                     NOW(), NOW()),
('SALE_CANCEL',            'Cancel sales',                     NOW(), NOW()),
('STOCK_READ',             'View stock levels',                NOW(), NOW()),
('STOCK_ADJUST',           'Adjust stock manually',            NOW(), NOW()),
('INVENTORY_MANAGE',       'Manage inventory sessions',        NOW(), NOW()),
('EXPENSE_READ',           'View expenses',                    NOW(), NOW()),
('EXPENSE_CREATE',         'Create and pay expenses',          NOW(), NOW()),
('PAYROLL_MANAGE',         'Manage payroll',                   NOW(), NOW()),
('FINANCIAL_REPORT_READ',  'View financial reports',           NOW(), NOW()),
('USER_MANAGE',            'Manage users and roles',           NOW(), NOW()),
('AUDIT_READ',             'View audit logs',                  NOW(), NOW()),
('PARTNERSHIP_MANAGE',     'Manage partners and distributions',NOW(), NOW());

-- Default roles
INSERT INTO roles (name, description, created_at, updated_at) VALUES
('ADMIN',              'Full system access',                               NOW(), NOW()),
('MANAGER',            'Business management access',                       NOW(), NOW()),
('CASHIER',            'Point of sale operations',                         NOW(), NOW()),
('INVENTORY_MANAGER',  'Stock and inventory management',                   NOW(), NOW());

-- ADMIN: all permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.name = 'ADMIN';

-- MANAGER: everything except USER_MANAGE
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'MANAGER' AND p.name != 'USER_MANAGE';

-- CASHIER: limited permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'CASHIER'
  AND p.name IN ('PRODUCT_READ', 'SALE_CREATE', 'STOCK_READ');

-- INVENTORY_MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'INVENTORY_MANAGER'
  AND p.name IN ('PRODUCT_READ', 'STOCK_READ', 'STOCK_ADJUST', 'INVENTORY_MANAGE');

-- Default admin user (password: Admin@123456 — MUST be changed in production)
INSERT INTO users (username, email, password_hash, active, created_at, updated_at)
VALUES ('admin', 'admin@cavedesvins.local',
        '$2a$12$Lj3UPt1vKvjjIz7nIrYw0eGfPJJzCfv8Zo4QCjCMGvnf8Tj1nLuBu',
        TRUE, NOW(), NOW());

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ADMIN';

-- Default business settings
INSERT INTO business_settings (setting_key, setting_value, description, created_at, updated_at) VALUES
('business.name',            'La Cave des Vins',      'Business name',               NOW(), NOW()),
('business.timezone',        'Africa/Antananarivo',   'Business timezone',           NOW(), NOW()),
('business.currency',        'MGA',                   'Currency code (Ariary)',       NOW(), NOW()),
('stock.allow_negative',     'false',                 'Allow negative stock balances',NOW(), NOW()),
('payroll.reinvestment_pct', '25',                    'Default profit reinvestment %',NOW(), NOW());
