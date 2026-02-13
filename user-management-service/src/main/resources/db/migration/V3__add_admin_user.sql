-- V3__add_admin_user.sql
-- Insert default admin user for system access
-- Password: Admin@123 (BCrypt encoded)

INSERT INTO users (username, email, password, first_name, last_name, phone_number, role)
VALUES (
    'admin',
    'admin@hansagiri.lk',
    '$2a$10$CDQmBu3AxkZ8Wdii2JY9YO04bfUHReMjbJ6nKNK9wkuziE4Ns/wwu',
    'System',
    'Administrator',
    '+94771234567',
    'ADMIN'
);

-- Insert a sample customer for testing
INSERT INTO users (username, email, password, first_name, last_name, phone_number, role)
VALUES (
    'customer1',
    'customer1@test.lk',
    '$2a$10$N9qo8uLOickgx2ZMRZoMy.VLxJLbJg0EYKzT0v1lNpXPfp6p3rxfW',
    'John',
    'Doe',
    '+94779876543',
    'CUSTOMER'
);
