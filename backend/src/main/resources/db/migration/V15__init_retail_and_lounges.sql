-- ==============================================================================
-- V15: Airport Terminal Concessions, Duty-Free Pre-Order, and VIP Lounges
-- ==============================================================================

CREATE TABLE IF NOT EXISTS concession_stores (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    store_name VARCHAR(100) NOT NULL,
    store_category VARCHAR(30) NOT NULL,
    terminal VARCHAR(20) NOT NULL,
    location_gate_ref VARCHAR(50) NOT NULL,
    opening_hours VARCHAR(50) NOT NULL DEFAULT '05:00 - 23:00',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_store_airport ON concession_stores(airport_id);

CREATE TABLE IF NOT EXISTS duty_free_products (
    id BIGSERIAL PRIMARY KEY,
    store_id BIGINT NOT NULL REFERENCES concession_stores(id) ON DELETE CASCADE,
    sku VARCHAR(30) NOT NULL UNIQUE,
    product_name VARCHAR(150) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    retail_price NUMERIC(10,2) NOT NULL,
    duty_free_price NUMERIC(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    stock_quantity INT NOT NULL DEFAULT 50,
    allow_gate_delivery BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_df_store ON duty_free_products(store_id);
CREATE INDEX idx_df_category ON duty_free_products(category);

CREATE TABLE IF NOT EXISTS duty_free_orders (
    id BIGSERIAL PRIMARY KEY,
    order_reference VARCHAR(30) NOT NULL UNIQUE,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES duty_free_products(id) ON DELETE RESTRICT,
    quantity INT NOT NULL DEFAULT 1,
    unit_price NUMERIC(10,2) NOT NULL,
    total_price NUMERIC(10,2) NOT NULL,
    pickup_type VARCHAR(20) NOT NULL DEFAULT 'GATE_DELIVERY',
    order_status VARCHAR(20) NOT NULL DEFAULT 'ORDERED',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_dforder_booking ON duty_free_orders(booking_id);

CREATE TABLE IF NOT EXISTS airport_lounges (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    lounge_name VARCHAR(100) NOT NULL,
    terminal VARCHAR(20) NOT NULL,
    tier_access_level VARCHAR(30) NOT NULL,
    capacity INT NOT NULL DEFAULT 120,
    walkin_day_pass_price NUMERIC(10,2) DEFAULT 75.00,
    has_showers BOOLEAN DEFAULT TRUE,
    has_nap_pods BOOLEAN DEFAULT TRUE,
    has_private_suites BOOLEAN DEFAULT FALSE,
    is_open_24h BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_lounge_airport ON airport_lounges(airport_id);

CREATE TABLE IF NOT EXISTS lounge_access_passes (
    id BIGSERIAL PRIMARY KEY,
    pass_number VARCHAR(30) NOT NULL UNIQUE,
    lounge_id BIGINT NOT NULL REFERENCES airport_lounges(id) ON DELETE CASCADE,
    booking_id BIGINT REFERENCES bookings(id) ON DELETE SET NULL,
    passenger_name VARCHAR(100) NOT NULL,
    pass_type VARCHAR(20) NOT NULL,
    valid_date DATE NOT NULL,
    is_checked_in BOOLEAN NOT NULL DEFAULT FALSE,
    checked_in_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_pass_lounge ON lounge_access_passes(lounge_id);
CREATE INDEX idx_pass_booking ON lounge_access_passes(booking_id);

-- Seed Sample Concession Stores & Duty-Free Products
INSERT INTO concession_stores (airport_id, store_name, store_category, terminal, location_gate_ref)
SELECT a.id, 'World Duty Free Flagship', 'DUTY_FREE', 'Terminal 4', 'Departure Hall, Concourse B'
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO duty_free_products (store_id, sku, product_name, brand, category, retail_price, duty_free_price)
SELECT s.id, 'PERF-CHANEL-NO5', 'Chanel No. 5 Eau de Parfum 100ml', 'Chanel', 'PERFUMES_COSMETICS', 165.00, 128.00
FROM concession_stores s WHERE s.store_name = 'World Duty Free Flagship' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO duty_free_products (store_id, sku, product_name, brand, category, retail_price, duty_free_price)
SELECT s.id, 'LIQ-MACALLAN-18', 'The Macallan 18 Year Double Cask Single Malt', 'The Macallan', 'LIQUOR_TOBACCO', 390.00, 310.00
FROM concession_stores s WHERE s.store_name = 'World Duty Free Flagship' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO duty_free_products (store_id, sku, product_name, brand, category, retail_price, duty_free_price)
SELECT s.id, 'TECH-SONY-WH1000', 'Sony WH-1000XM5 Wireless Noise-Canceling', 'Sony', 'TECH_TRAVEL', 399.00, 329.00
FROM concession_stores s WHERE s.store_name = 'World Duty Free Flagship' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed Sample Airport Lounges
INSERT INTO airport_lounges (airport_id, lounge_name, terminal, tier_access_level, capacity, walkin_day_pass_price, has_showers, has_nap_pods, has_private_suites)
SELECT a.id, 'SkyHigh Diamond First Lounge', 'Terminal 4', 'FIRST_CLASS_ONLY', 150, 120.00, TRUE, TRUE, TRUE
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO airport_lounges (airport_id, lounge_name, terminal, tier_access_level, capacity, walkin_day_pass_price, has_showers, has_nap_pods, has_private_suites)
SELECT a.id, 'Oasis Executive Club Lounge', 'Terminal 4', 'GOLD_ABOVE', 200, 65.00, TRUE, FALSE, FALSE
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;
