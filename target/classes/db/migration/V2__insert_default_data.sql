-- Insert roles
INSERT INTO roles (name) VALUES ('ADMIN');
INSERT INTO roles (name) VALUES ('TRADER');
INSERT INTO roles (name) VALUES ('VIEWER');

-- Insert default users (password is 'password' BCrypt hashed)
-- BCrypt hash for 'password' is: $2a$10$Y5MjP90qc/jM8FpSEXi6sull8RKtCIyrQRHZms11zNVu0kSnYA3r2
INSERT INTO users (username, password, email) VALUES 
('admin', '$2a$10$Y5MjP90qc/jM8FpSEXi6sull8RKtCIyrQRHZms11zNVu0kSnYA3r2', 'admin@tradeflow.com'),
('trader', '$2a$10$Y5MjP90qc/jM8FpSEXi6sull8RKtCIyrQRHZms11zNVu0kSnYA3r2', 'trader@tradeflow.com'),
('viewer', '$2a$10$Y5MjP90qc/jM8FpSEXi6sull8RKtCIyrQRHZms11zNVu0kSnYA3r2', 'viewer@tradeflow.com');

-- Map users to roles
-- admin -> ADMIN (role_id 1), TRADER (role_id 2), VIEWER (role_id 3)
INSERT INTO user_roles (user_id, role_id) VALUES 
((SELECT id FROM users WHERE username = 'admin'), 1),
((SELECT id FROM users WHERE username = 'admin'), 2),
((SELECT id FROM users WHERE username = 'admin'), 3);

-- trader -> TRADER (role_id 2), VIEWER (role_id 3)
INSERT INTO user_roles (user_id, role_id) VALUES 
((SELECT id FROM users WHERE username = 'trader'), 2),
((SELECT id FROM users WHERE username = 'trader'), 3);

-- viewer -> VIEWER (role_id 3)
INSERT INTO user_roles (user_id, role_id) VALUES 
((SELECT id FROM users WHERE username = 'viewer'), 3);
