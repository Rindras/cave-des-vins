-- Attachment URL on expenses and recurring expenses
ALTER TABLE expenses ADD COLUMN attachment_url VARCHAR(1000) AFTER notes;
ALTER TABLE recurring_expenses ADD COLUMN attachment_url VARCHAR(1000) AFTER end_date;

-- Default expense categories
INSERT IGNORE INTO expense_categories (name, description, expense_type, active, created_at, updated_at) VALUES
('Loyer',           'Loyer du local commercial',                 'FIXED',       TRUE, NOW(), NOW()),
('Électricité',     'Facture électricité',                       'FIXED',       TRUE, NOW(), NOW()),
('Eau',             'Facture eau',                               'FIXED',       TRUE, NOW(), NOW()),
('Internet / Tél',  'Abonnement internet et téléphone',          'FIXED',       TRUE, NOW(), NOW()),
('Salaires',        'Charges salariales',                        'FIXED',       TRUE, NOW(), NOW()),
('Maintenance',     'Entretien et réparations',                  'VARIABLE',    TRUE, NOW(), NOW()),
('Fournitures',     'Fournitures de bureau et emballages',       'VARIABLE',    TRUE, NOW(), NOW()),
('Transport',       'Frais de transport et livraison',           'VARIABLE',    TRUE, NOW(), NOW()),
('Impôts & Taxes',  'Impôts, taxes et charges fiscales',         'FIXED',       TRUE, NOW(), NOW()),
('Autre',           'Dépenses diverses',                         'EXCEPTIONAL', TRUE, NOW(), NOW());
