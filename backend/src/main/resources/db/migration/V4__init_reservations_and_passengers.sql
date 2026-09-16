-- ==============================================================================
-- V4: Passenger Manifest, PNR Reservations & Concurrency-Safe Seat Allocations
-- ==============================================================================

-- 1. Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    id BIGSERIAL PRIMARY KEY,
    pnr CHAR(6) NOT NULL UNIQUE,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    contact_email VARCHAR(120) NOT NULL,
    contact_phone VARCHAR(30) NOT NULL,
    booking_status VARCHAR(20) NOT NULL DEFAULT 'INITIATED',
    total_amount NUMERIC(10, 2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    booking_reference VARCHAR(36) NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_booking_positive_amount CHECK (total_amount >= 0)
);

CREATE INDEX idx_bookings_pnr ON bookings(pnr);
CREATE INDEX idx_bookings_user ON bookings(user_id);
CREATE INDEX idx_bookings_status ON bookings(booking_status);

-- 2. Passengers Table
CREATE TABLE IF NOT EXISTS passengers (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    title VARCHAR(10) NOT NULL DEFAULT 'MR',
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(10) NOT NULL,
    passport_number VARCHAR(30),
    passport_expiry DATE,
    nationality VARCHAR(50),
    passenger_type VARCHAR(20) NOT NULL DEFAULT 'ADULT',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_passengers_booking ON passengers(booking_id);

-- 3. Booking Flights Join Table (Supports multi-segment/round-trip bookings)
CREATE TABLE IF NOT EXISTS booking_flights (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE RESTRICT,
    flight_sequence INT NOT NULL DEFAULT 1,
    cabin_class VARCHAR(20) NOT NULL DEFAULT 'ECONOMY',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_booking_flight UNIQUE (booking_id, flight_id)
);

CREATE INDEX idx_booking_flights_booking ON booking_flights(booking_id);
CREATE INDEX idx_booking_flights_flight ON booking_flights(flight_id);

-- 4. Flight Seat Allocations Table
CREATE TABLE IF NOT EXISTS flight_seat_allocations (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE RESTRICT,
    seat_id BIGINT NOT NULL REFERENCES seats(id) ON DELETE RESTRICT,
    passenger_id BIGINT NOT NULL REFERENCES passengers(id) ON DELETE CASCADE,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    allocation_status VARCHAR(20) NOT NULL DEFAULT 'LOCKED',
    lock_expiration_time TIMESTAMP WITH TIME ZONE NOT NULL,
    seat_price NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_flight_seat UNIQUE (flight_id, seat_id)
);

CREATE INDEX idx_seat_alloc_flight ON flight_seat_allocations(flight_id);
CREATE INDEX idx_seat_alloc_status ON flight_seat_allocations(allocation_status);
CREATE INDEX idx_seat_alloc_lock_expiry ON flight_seat_allocations(lock_expiration_time);

-- ==============================================================================
-- Realistic Seed Data
-- ==============================================================================

-- Seed Sample Booking for Traveler Customer (user id from V1 or customer email)
INSERT INTO bookings (
    pnr, contact_email, contact_phone, booking_status, total_amount, currency, booking_reference
) VALUES (
    'KL82M9', 'customer@test.com', '+1 555-0199', 'CONFIRMED', 520.00, 'USD', 'b8c6a0f7-1111-4f11-9a11-5832a8190001'
) ON CONFLICT (pnr) DO NOTHING;

-- Seed Passenger for KL82M9
INSERT INTO passengers (
    booking_id, title, first_name, last_name, date_of_birth, gender, passport_number, nationality, passenger_type
)
SELECT b.id, 'MR', 'Alex', 'Taylor', '1990-06-15', 'MALE', 'P98412498', 'American', 'ADULT'
FROM bookings b WHERE b.pnr = 'KL82M9'
ON CONFLICT DO NOTHING;

-- Associate Flight SF101 with Booking KL82M9
INSERT INTO booking_flights (booking_id, flight_id, flight_sequence, cabin_class)
SELECT b.id, f.id, 1, 'ECONOMY'
FROM bookings b, flights f
WHERE b.pnr = 'KL82M9' AND f.flight_number = 'SF101'
ON CONFLICT DO NOTHING;

-- Allocate Seat 20A for Alex Taylor on SF101
INSERT INTO flight_seat_allocations (
    flight_id, seat_id, passenger_id, booking_id, allocation_status, lock_expiration_time, seat_price
)
SELECT f.id, s.id, p.id, b.id, 'CONFIRMED', CURRENT_TIMESTAMP + INTERVAL '30 DAYS', 0.00
FROM bookings b
JOIN passengers p ON p.booking_id = b.id
JOIN flights f ON f.flight_number = 'SF101'
JOIN seats s ON s.aircraft_id = f.aircraft_id AND s.seat_number = '20A'
WHERE b.pnr = 'KL82M9'
ON CONFLICT DO NOTHING;
