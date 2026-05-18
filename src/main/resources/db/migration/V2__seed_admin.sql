INSERT INTO users (email, password_hash, full_name, role, status)
VALUES ('admin@example.com', '$2a$10$uL3.VMnaFzzSOlzDMjkbNuV0WqlgsEt4pGgNPtR0F.GdmmVxQL1Sa', 'Admin User', 'ADMIN', 'ACTIVE')
ON CONFLICT (email) DO NOTHING;

INSERT INTO wallets (user_id, currency, balance)
SELECT id, 'VND', 0 FROM users WHERE email = 'admin@example.com'
ON CONFLICT (user_id, currency) DO NOTHING;
