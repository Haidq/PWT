CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(200) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('TEAM_MEMBER', 'PM', 'PMO', 'ADMIN')),
    department VARCHAR(200),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Seed admin user (temporary password: admin123)
-- Password must be changed on first login.
INSERT INTO users (username, email, password_hash, display_name, role, active)
VALUES (
    'admin',
    'admin@pwt.local',
    '$2b$10$AQjsnqlrt.XBFV2BnxoOIOjqLXUznS0BplUkEpwrgxd2PGY6gyome',
    'System Administrator',
    'ADMIN',
    TRUE
);
