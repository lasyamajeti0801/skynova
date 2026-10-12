-- ==============================================================================
-- V12: Ancillary Services, IFEC, Gourmet In-Flight Dining, and Carbon Offsets
-- ==============================================================================

CREATE TABLE IF NOT EXISTS ancillary_catalog (
    id BIGSERIAL PRIMARY KEY,
    service_code VARCHAR(30) NOT NULL UNIQUE,
    category VARCHAR(30) NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    available_cabin_classes VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_ancillary_category ON ancillary_catalog(category);
CREATE INDEX idx_ancillary_code ON ancillary_catalog(service_code);

CREATE TABLE IF NOT EXISTS booking_ancillary_orders (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    ancillary_item_id BIGINT NOT NULL REFERENCES ancillary_catalog(id) ON DELETE CASCADE,
    passenger_id BIGINT REFERENCES passengers(id) ON DELETE SET NULL,
    flight_id BIGINT REFERENCES flights(id) ON DELETE SET NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price NUMERIC(10,2) NOT NULL,
    total_price NUMERIC(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    special_instructions VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_ancillary_order_booking ON booking_ancillary_orders(booking_id);
CREATE INDEX idx_ancillary_order_flight ON booking_ancillary_orders(flight_id);

CREATE TABLE IF NOT EXISTS inflight_meal_options (
    id BIGSERIAL PRIMARY KEY,
    ancillary_item_id BIGINT REFERENCES ancillary_catalog(id) ON DELETE CASCADE,
    meal_code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    dietary_type VARCHAR(50) NOT NULL,
    calories INT,
    allergens VARCHAR(100),
    is_halal_certified BOOLEAN NOT NULL DEFAULT FALSE,
    is_kosher_certified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS wifi_access_passes (
    id BIGSERIAL PRIMARY KEY,
    access_voucher_code VARCHAR(36) NOT NULL UNIQUE,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    plan_name VARCHAR(50) NOT NULL,
    device_limit INT NOT NULL DEFAULT 1,
    bandwidth_mbps INT NOT NULL DEFAULT 25,
    is_unlimited_streaming BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_wifi_booking ON wifi_access_passes(booking_id);
CREATE INDEX idx_wifi_code ON wifi_access_passes(access_voucher_code);

CREATE TABLE IF NOT EXISTS carbon_offset_contributions (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    co2_kg_offset NUMERIC(10,2) NOT NULL,
    contribution_amount NUMERIC(10,2) NOT NULL,
    saf_investment_share NUMERIC(4,2) NOT NULL DEFAULT 0.80,
    certificate_number VARCHAR(36) NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_co2_booking ON carbon_offset_contributions(booking_id);

-- Seed Default Ancillary Catalog Services
INSERT INTO ancillary_catalog (service_code, category, title, description, price, currency, available_cabin_classes, is_active)
VALUES
('WIFI-1HR-MSG', 'SATELLITE_WIFI', '1-Hour In-Flight Chat & Messaging', 'Unlimited WhatsApp, iMessage, and WeChat messaging for 60 minutes.', 4.99, 'USD', 'ECONOMY,PREMIUM_ECONOMY,BUSINESS,FIRST', TRUE),
('WIFI-FLT-SURF', 'SATELLITE_WIFI', 'Full Flight High-Speed Satellite Wi-Fi', 'Stream, browse, and work with ultra-fast Ku/Ka satellite broadband throughout the flight.', 18.50, 'USD', 'ECONOMY,PREMIUM_ECONOMY,BUSINESS,FIRST', TRUE),
('VIP-FASTTRACK', 'AIRPORT_VIP', 'Priority VIP Fast-Track Security & Passport', 'Bypass terminal queues with exclusive VIP security and expedited border clearance lanes.', 35.00, 'USD', 'ECONOMY,PREMIUM_ECONOMY,BUSINESS,FIRST', TRUE),
('MEAL-CHEF-STEAK', 'DINING_PREORDER', 'Signature Grilled Beef Tenderloin with Truffle Jus', 'Premium filet mignon with Dauphinoise potatoes and roasted asparagus prepared by Master Chef.', 28.00, 'USD', 'ECONOMY,PREMIUM_ECONOMY,BUSINESS,FIRST', TRUE),
('MEAL-VEGAN-CURRY', 'DINING_PREORDER', 'Plant-Based Royal Kerala Coconut Curry', 'Authentic spiced chickpea and roasted sweet potato curry with basmati pilaf and naan.', 16.00, 'USD', 'ECONOMY,PREMIUM_ECONOMY,BUSINESS,FIRST', TRUE),
('SEAT-EXTRA-LEGROOM', 'SEAT_ADDON', 'Emergency Exit Row Extra Legroom Space', 'Up to 38 inches of pitch with ample knee clearance for maximum in-flight relaxation.', 45.00, 'USD', 'ECONOMY', TRUE),
('CO2-SAF-OFFSET-500', 'CARBON_OFFSET', 'Certified Flight Carbon Offset & SAF Support', 'Neutralize 500kg of flight CO2 emissions through audited reforestation and Sustainable Aviation Fuel (SAF).', 12.00, 'USD', 'ECONOMY,PREMIUM_ECONOMY,BUSINESS,FIRST', TRUE)
ON CONFLICT (service_code) DO NOTHING;

-- Seed Inflight Meal Diet Options
INSERT INTO inflight_meal_options (meal_code, name, dietary_type, calories, allergens, is_halal_certified, is_kosher_certified)
VALUES
('VGML', 'Vegan Gourmet Dahl Bowl', 'VEGAN', 480, 'None', TRUE, TRUE),
('KSML', 'Glatt Kosher Braised Brisket', 'KOSHER', 650, 'None', FALSE, TRUE),
('MOML', 'Halal Roasted Chicken Biryani', 'HALAL', 720, 'Dairy', TRUE, FALSE),
('GFML', 'Gluten-Free Herb Poached Salmon', 'GLUTEN_FREE', 520, 'Fish', TRUE, TRUE),
('CHML', 'Kids Crispy Chicken Tenders & Fries', 'CHILDREN', 580, 'Gluten,Egg', TRUE, FALSE)
ON CONFLICT (meal_code) DO NOTHING;
