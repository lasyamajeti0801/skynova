-- ==============================================================================
-- V11: Frequent Flyer & Loyalty Rewards Program Subsystem
-- ==============================================================================

CREATE TABLE IF NOT EXISTS loyalty_accounts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    account_number VARCHAR(30) NOT NULL UNIQUE,
    tier VARCHAR(20) NOT NULL DEFAULT 'BRONZE',
    points_balance BIGINT NOT NULL DEFAULT 0,
    lifetime_points BIGINT NOT NULL DEFAULT 0,
    tier_qualifying_points BIGINT NOT NULL DEFAULT 0,
    tier_qualifying_sectors INT NOT NULL DEFAULT 0,
    tier_start_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    tier_expiry_date TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_loyalty_user ON loyalty_accounts(user_id);
CREATE INDEX idx_loyalty_tier ON loyalty_accounts(tier);
CREATE INDEX idx_loyalty_number ON loyalty_accounts(account_number);

CREATE TABLE IF NOT EXISTS loyalty_tier_benefits (
    id BIGSERIAL PRIMARY KEY,
    tier VARCHAR(20) NOT NULL UNIQUE,
    tier_name VARCHAR(50) NOT NULL,
    qualifying_points_needed BIGINT NOT NULL,
    qualifying_sectors_needed INT NOT NULL,
    bonus_multiplier NUMERIC(4,2) NOT NULL DEFAULT 1.00,
    lounge_access BOOLEAN NOT NULL DEFAULT FALSE,
    priority_checkin BOOLEAN NOT NULL DEFAULT FALSE,
    priority_boarding BOOLEAN NOT NULL DEFAULT FALSE,
    extra_baggage_kg INT NOT NULL DEFAULT 0,
    free_seat_selection BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS mileage_transactions (
    id BIGSERIAL PRIMARY KEY,
    loyalty_account_id BIGINT NOT NULL REFERENCES loyalty_accounts(id) ON DELETE CASCADE,
    booking_id BIGINT REFERENCES bookings(id) ON DELETE SET NULL,
    flight_id BIGINT REFERENCES flights(id) ON DELETE SET NULL,
    transaction_type VARCHAR(30) NOT NULL,
    points BIGINT NOT NULL,
    description VARCHAR(200) NOT NULL,
    transaction_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_tx_account ON mileage_transactions(loyalty_account_id);
CREATE INDEX idx_tx_type ON mileage_transactions(transaction_type);
CREATE INDEX idx_tx_date ON mileage_transactions(transaction_date);

CREATE TABLE IF NOT EXISTS award_redemptions (
    id BIGSERIAL PRIMARY KEY,
    redemption_code VARCHAR(36) NOT NULL UNIQUE,
    loyalty_account_id BIGINT NOT NULL REFERENCES loyalty_accounts(id) ON DELETE CASCADE,
    reward_type VARCHAR(40) NOT NULL,
    points_spent BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    expiry_date TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_award_account ON award_redemptions(loyalty_account_id);
CREATE INDEX idx_award_code ON award_redemptions(redemption_code);

CREATE TABLE IF NOT EXISTS family_pool_members (
    id BIGSERIAL PRIMARY KEY,
    head_account_id BIGINT NOT NULL REFERENCES loyalty_accounts(id) ON DELETE CASCADE,
    member_account_id BIGINT NOT NULL REFERENCES loyalty_accounts(id) ON DELETE CASCADE,
    relationship VARCHAR(50) NOT NULL,
    contribution_percentage INT NOT NULL DEFAULT 100,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_family_pool_pair UNIQUE (head_account_id, member_account_id)
);

-- Seed Default Tier Benefits
INSERT INTO loyalty_tier_benefits (tier, tier_name, qualifying_points_needed, qualifying_sectors_needed, bonus_multiplier, lounge_access, priority_checkin, priority_boarding, extra_baggage_kg, free_seat_selection)
VALUES
('BRONZE', 'SkyHigh Bronze Entry', 0, 0, 1.00, FALSE, FALSE, FALSE, 0, FALSE),
('SILVER', 'SkyHigh Silver Explorer', 25000, 20, 1.25, FALSE, TRUE, TRUE, 10, TRUE),
('GOLD', 'SkyHigh Gold Prestige', 50000, 40, 1.50, TRUE, TRUE, TRUE, 20, TRUE),
('PLATINUM', 'SkyHigh Platinum VIP', 100000, 70, 1.75, TRUE, TRUE, TRUE, 32, TRUE),
('DIAMOND', 'SkyHigh Diamond Elite', 175000, 100, 2.00, TRUE, TRUE, TRUE, 40, TRUE)
ON CONFLICT (tier) DO NOTHING;

-- Seed Sample Loyalty Account for Traveler
INSERT INTO loyalty_accounts (user_id, account_number, tier, points_balance, lifetime_points, tier_qualifying_points, tier_qualifying_sectors, tier_expiry_date)
SELECT u.id, 'SH-88492041', 'GOLD', 48500, 125000, 52000, 42, CURRENT_TIMESTAMP + INTERVAL '365 DAYS'
FROM users u
WHERE u.username = 'traveler'
LIMIT 1
ON CONFLICT (user_id) DO NOTHING;

-- Seed Sample Mileage History for Traveler
INSERT INTO mileage_transactions (loyalty_account_id, transaction_type, points, description, transaction_date)
SELECT la.id, 'FLIGHT_EARN', 3450, 'Flight SF101 JFK -> LHR Premium Economy', CURRENT_TIMESTAMP - INTERVAL '14 DAYS'
FROM loyalty_accounts la
WHERE la.account_number = 'SH-88492041'
LIMIT 1;

INSERT INTO mileage_transactions (loyalty_account_id, transaction_type, points, description, transaction_date)
SELECT la.id, 'TIER_BONUS', 1725, 'Gold Elite Tier 50% Accrual Bonus', CURRENT_TIMESTAMP - INTERVAL '14 DAYS'
FROM loyalty_accounts la
WHERE la.account_number = 'SH-88492041'
LIMIT 1;
