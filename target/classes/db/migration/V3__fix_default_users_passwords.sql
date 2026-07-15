-- Update preloaded users with the correct BCrypt hash for 'password'
UPDATE users 
SET password = '$2a$10$Y5MjP90qc/jM8FpSEXi6sull8RKtCIyrQRHZms11zNVu0kSnYA3r2' 
WHERE username IN ('admin', 'trader', 'viewer');
