-- ==============================================================================
-- V5: Pricing Engine, Tax Surcharges, Coupons, Payments, Invoicing & Refunds
-- ==============================================================================

-- 1. Fare Rules Table
CREATE TABLE IF NOT EXISTS fare_rules (
    id BIGSERIAL PRIMARY KEY,
    airline_id BIGINT NOT NULL REFERENCES airlines(id) ON DELETE CASCADE,
    route_id BIGINT REFERENCES routes(id) ON DELETE CASCADE,
    cabin_class VARCHAR(20) NOT NULL DEFAULT 'ECONOMY',
    base_rate_per_km NUMERIC(10, 4) NOT NULL DEFAULT 0.0800,
    fuel_surcharge_percent NUMERIC(5, 2) NOT NULL DEFAULT 12.50,
    airport_tax NUMERIC(10, 2) NOT NULL DEFAULT 35.00,
    vat_percent NUMERIC(5, 2) NOT NULL DEFAULT 18.00,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_fare_rules_airline ON fare_rules(airline_id);
CREATE INDEX idx_fare_rules_route ON fare_rules(route_id);

-- 2. Promotional Coupons Table
CREATE TABLE IF NOT EXISTS coupons (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    discount_type VARCHAR(20) NOT NULL DEFAULT 'PERCENTAGE',
    discount_value NUMERIC(10, 2) NOT NULL,
    min_booking_amount NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    max_discount_cap NUMERIC(10, 2),
    valid_from TIMESTAMP WITH TIME ZONE NOT NULL,
    valid_until TIMESTAMP WITH TIME ZONE NOT NULL,
    usage_limit INT NOT NULL DEFAULT 1000,
    used_count INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_coupon_positive_discount CHECK (discount_value > 0)
);

CREATE INDEX idx_coupons_code ON coupons(code);

-- 3. Payments Table
CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    payment_reference VARCHAR(36) NOT NULL UNIQUE,
    payment_method VARCHAR(20) NOT NULL DEFAULT 'CREDIT_CARD',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    amount NUMERIC(10, 2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    transaction_id VARCHAR(100) UNIQUE,
    idempotency_key VARCHAR(100) UNIQUE,
    payment_gateway_response TEXT,
    failure_reason VARCHAR(255),
    paid_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_payment_positive_amount CHECK (amount >= 0)
);

CREATE INDEX idx_payments_booking ON payments(booking_id);
CREATE INDEX idx_payments_ref ON payments(payment_reference);
CREATE INDEX idx_payments_status ON payments(payment_status);

-- 4. Fiscal Invoices Table
CREATE TABLE IF NOT EXISTS invoices (
    id BIGSERIAL PRIMARY KEY,
    invoice_number VARCHAR(30) NOT NULL UNIQUE,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    payment_id BIGINT REFERENCES payments(id) ON DELETE SET NULL,
    customer_name VARCHAR(120) NOT NULL,
    customer_email VARCHAR(120) NOT NULL,
    billing_address TEXT,
    tax_id VARCHAR(50),
    base_amount NUMERIC(10, 2) NOT NULL,
    fuel_surcharge NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    airport_tax NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    vat_amount NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    discount_amount NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    total_amount NUMERIC(10, 2) NOT NULL,
    invoice_status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    issued_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_invoices_number ON invoices(invoice_number);
CREATE INDEX idx_invoices_booking ON invoices(booking_id);

-- 5. Cancellation Refunds Table
CREATE TABLE IF NOT EXISTS refunds (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    payment_id BIGINT NOT NULL REFERENCES payments(id) ON DELETE CASCADE,
    refund_reference VARCHAR(36) NOT NULL UNIQUE,
    original_amount NUMERIC(10, 2) NOT NULL,
    cancellation_penalty NUMERIC(10, 2) NOT NULL,
    refund_amount NUMERIC(10, 2) NOT NULL,
    refund_status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED',
    reason VARCHAR(255),
    processed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_refunds_booking ON refunds(booking_id);
CREATE INDEX idx_refunds_ref ON refunds(refund_reference);

-- ==============================================================================
-- Realistic Seed Data
-- ==============================================================================

-- Seed Base Fare Rules
INSERT INTO fare_rules (
    airline_id, cabin_class, base_rate_per_km, fuel_surcharge_percent, airport_tax, vat_percent, is_active
) VALUES
(1, 'ECONOMY', 0.0850, 12.50, 35.00, 18.00, TRUE),
(1, 'PREMIUM_ECONOMY', 0.1200, 12.50, 45.00, 18.00, TRUE),
(1, 'BUSINESS', 0.2200, 15.00, 60.00, 18.00, TRUE),
(1, 'FIRST', 0.3800, 15.00, 80.00, 18.00, TRUE)
ON CONFLICT DO NOTHING;

-- Seed Promotional Coupons
INSERT INTO coupons (
    code, discount_type, discount_value, min_booking_amount, max_discount_cap, valid_from, valid_until, usage_limit, used_count, is_active
) VALUES
('FLY2026', 'PERCENTAGE', 15.00, 200.00, 100.00, CURRENT_TIMESTAMP - INTERVAL '10 DAYS', CURRENT_TIMESTAMP + INTERVAL '180 DAYS', 5000, 12, TRUE),
('FIRSTFLY', 'FIXED_AMOUNT', 50.00, 300.00, 50.00, CURRENT_TIMESTAMP - INTERVAL '10 DAYS', CURRENT_TIMESTAMP + INTERVAL '180 DAYS', 2000, 45, TRUE),
('AEROPROMO', 'PERCENTAGE', 10.00, 150.00, 75.00, CURRENT_TIMESTAMP - INTERVAL '10 DAYS', CURRENT_TIMESTAMP + INTERVAL '180 DAYS', 1000, 5, TRUE)
ON CONFLICT (code) DO NOTHING;

-- Seed Sample Payment for Booking KL82M9
INSERT INTO payments (
    booking_id, payment_reference, payment_method, payment_status, amount, currency, transaction_id, idempotency_key, paid_at
)
SELECT b.id, 'p9901f8e-2222-4a22-8b22-6943b9200001', 'CREDIT_CARD', 'COMPLETED', b.total_amount, b.currency, 'TXN-98421049281', 'IDEMP-98421049281', CURRENT_TIMESTAMP
FROM bookings b WHERE b.pnr = 'KL82M9'
ON CONFLICT (payment_reference) DO NOTHING;

-- Seed Sample Invoice for Booking KL82M9
INSERT INTO invoices (
    invoice_number, booking_id, customer_name, customer_email, billing_address,
    base_amount, fuel_surcharge, airport_tax, vat_amount, discount_amount, total_amount, invoice_status
)
SELECT 'INV-2026-00001', b.id, 'Alex Taylor', b.contact_email, '742 Evergreen Terrace, Springfield, OR',
       380.00, 47.50, 35.00, 57.50, 0.00, 520.00, 'PAID'
FROM bookings b WHERE b.pnr = 'KL82M9'
ON CONFLICT (invoice_number) DO NOTHING;
