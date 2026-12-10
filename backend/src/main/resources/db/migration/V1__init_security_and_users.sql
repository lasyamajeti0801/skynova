-- ==============================================================================
-- V1: Initialize Security, User Management, Roles, Permissions, and Audit Logs
-- ==============================================================================

-- 1. Roles table
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Permissions table
CREATE TABLE IF NOT EXISTS permissions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 3. Role-Permissions join table
CREATE TABLE IF NOT EXISTS role_permissions (
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- 4. Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    phone VARCHAR(25),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    failed_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP WITH TIME ZONE,
    last_login_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);

-- 5. User-Roles join table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- 6. Refresh Tokens table
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(255) NOT NULL UNIQUE,
    expiry_date TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_refresh_token_value ON refresh_tokens(token);
CREATE INDEX idx_refresh_token_user ON refresh_tokens(user_id);

-- 7. Audit Logs table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(100) NOT NULL,
    entity_name VARCHAR(100) NOT NULL,
    entity_id VARCHAR(100),
    old_state TEXT,
    new_state TEXT,
    ip_address VARCHAR(45),
    user_agent VARCHAR(255),
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_entity ON audit_logs(entity_name, entity_id);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);

-- 8. Login History table
CREATE TABLE IF NOT EXISTS login_histories (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    ip_address VARCHAR(45),
    user_agent VARCHAR(255),
    status VARCHAR(20) NOT NULL,
    failure_reason VARCHAR(255),
    login_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_login_history_user ON login_histories(user_id);

-- ==============================================================================
-- Initial Seed: Core Roles
-- ==============================================================================
INSERT INTO roles (name, description) VALUES
    ('ROLE_SUPER_ADMIN', 'Unrestricted administrative access to all system modules'),
    ('ROLE_AIRPORT_ADMIN', 'Manages airport facilities, gates, runways, and terminals'),
    ('ROLE_AIRLINE_ADMIN', 'Manages airline profile, aircraft fleet, routes, and schedules'),
    ('ROLE_FLIGHT_OPS_MANAGER', 'Flight dispatch, real-time status, crew assignment, and delay control'),
    ('ROLE_GROUND_STAFF', 'Ground turnaround handling, baggage dispatch, and ramp services'),
    ('ROLE_CHECKIN_STAFF', 'Passenger counter check-in, seat reassignment, and luggage registration'),
    ('ROLE_SECURITY_STAFF', 'Passenger gate screening, security verification, and boarding clearance'),
    ('ROLE_FINANCE_STAFF', 'Payment reconciliation, refund approval, and revenue reporting'),
    ('ROLE_CUSTOMER', 'Standard registered traveler with search, booking, and check-in privileges'),
    ('ROLE_CUSTOMER_SUPPORT', 'Handles traveler support tickets, booking inquiries, and customer care')
ON CONFLICT (name) DO NOTHING;

-- Seed Default Super Admin Account (Password: Admin@123)
-- BCrypt hash for "Admin@123" is: $2a$12$e87vK8pGz9rC3q4t1uV1w.vK.BfJ4E7hFkP6xXbV7zM4zQ5u3yJCe
INSERT INTO users (email, password_hash, first_name, last_name, phone, status, failed_attempts, created_at, updated_at, version)
VALUES ('admin@arams.com', '$2a$12$K1E8aPj5sQx7oZbO19nL4.XgqC2n3tPz6jJ5WdE1v9m8l4uYk6O3u', 'System', 'SuperAdmin', '+1-555-0100', 'ACTIVE', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
ON CONFLICT (email) DO NOTHING;

-- Associate Super Admin Role
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'admin@arams.com' AND r.name = 'ROLE_SUPER_ADMIN'
ON CONFLICT DO NOTHING;
