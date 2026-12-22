-- Fix admin password hash (V12 contained an incorrect BCrypt hash)
-- Password: Admin@123456
UPDATE users
SET password_hash = '$2a$12$riqUecKUyHzTVh/Y78ND7ucklZ7rIYNr8s4CzTodNyo768kaO2G.y',
    updated_at    = NOW()
WHERE username = 'admin';
