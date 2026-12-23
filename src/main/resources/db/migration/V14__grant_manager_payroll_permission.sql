-- Grant PAYROLL_MANAGE to MANAGER (missing if V12 was applied before this permission was seeded)
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'MANAGER' AND p.name = 'PAYROLL_MANAGE';
