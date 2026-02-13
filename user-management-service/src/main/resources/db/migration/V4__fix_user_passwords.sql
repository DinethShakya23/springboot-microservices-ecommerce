-- V4__fix_user_passwords.sql
-- Fix incorrect BCrypt hashes from V3 migration

-- Update admin password: Admin@123 (BCrypt encoded with strength 10)
UPDATE users
SET password = '$2a$10$RYU6nAoLJaShx4Ui6SjTC.IbkQ9azmOsKJswGhAySLHkuv0XLFRUW',
    updated_at = CURRENT_TIMESTAMP
WHERE username = 'admin';

-- Update customer1 password: admin123 (BCrypt encoded with strength 10)
UPDATE users
SET password = '$2a$10$shyQLnJ.ITXcFZTU4Imy1.JOq8iBTV0FuWbeg0WzG05wnRokTAb3W',
    updated_at = CURRENT_TIMESTAMP
WHERE username = 'customer1';
