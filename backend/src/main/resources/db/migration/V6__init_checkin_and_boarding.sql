-- ==============================================================================
-- V6: Passenger Check-In, Digital Boarding Passes & Gate Scanning Manifest
-- ==============================================================================

-- 1. Check-in Records Table
CREATE TABLE IF NOT EXISTS check_in_records (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE RESTRICT,
    passenger_id BIGINT NOT NULL REFERENCES passengers(id) ON DELETE CASCADE,
    seat_id BIGINT NOT NULL REFERENCES seats(id) ON DELETE RESTRICT,
    sequence_number INT NOT NULL,
    check_in_status VARCHAR(20) NOT NULL DEFAULT 'CHECKED_IN',
    checked_in_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    boarded_at TIMESTAMP WITH TIME ZONE,
    gate_id BIGINT REFERENCES gates(id) ON DELETE SET NULL,
    barcode_payload TEXT NOT NULL UNIQUE,
    baggage_count INT NOT NULL DEFAULT 0,
    baggage_total_weight_kg NUMERIC(5, 2) DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_flight_passenger_checkin UNIQUE (flight_id, passenger_id)
);

CREATE INDEX idx_checkin_flight ON check_in_records(flight_id);
CREATE INDEX idx_checkin_passenger ON check_in_records(passenger_id);
CREATE INDEX idx_checkin_status ON check_in_records(check_in_status);
CREATE INDEX idx_checkin_barcode ON check_in_records(barcode_payload);

-- 2. Boarding Passes Table
CREATE TABLE IF NOT EXISTS boarding_passes (
    id BIGSERIAL PRIMARY KEY,
    check_in_record_id BIGINT NOT NULL UNIQUE REFERENCES check_in_records(id) ON DELETE CASCADE,
    boarding_pass_number VARCHAR(36) NOT NULL UNIQUE,
    barcode_data TEXT NOT NULL,
    electronic_ticket_number VARCHAR(30) NOT NULL,
    boarding_time TIMESTAMP WITH TIME ZONE NOT NULL,
    gate_closing_time TIMESTAMP WITH TIME ZONE NOT NULL,
    boarding_group VARCHAR(10) NOT NULL DEFAULT 'GROUP 3',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_boarding_pass_number ON boarding_passes(boarding_pass_number);

-- ==============================================================================
-- Realistic Seed Data
-- ==============================================================================

-- Seed Check-in Record for Alex Taylor on SF101
INSERT INTO check_in_records (
    booking_id, flight_id, passenger_id, seat_id, sequence_number, check_in_status,
    checked_in_at, barcode_payload, baggage_count, baggage_total_weight_kg
)
SELECT b.id, f.id, p.id, s.id, 1, 'CHECKED_IN',
       CURRENT_TIMESTAMP, 'M1TAYLOR/ALEX        EKL82M9 JFKLHRSF 0101 248Y020A0001 147', 1, 22.50
FROM bookings b
JOIN passengers p ON p.booking_id = b.id
JOIN flights f ON f.flight_number = 'SF101'
JOIN seats s ON s.aircraft_id = f.aircraft_id AND s.seat_number = '20A'
WHERE b.pnr = 'KL82M9'
ON CONFLICT (flight_id, passenger_id) DO NOTHING;

-- Seed Boarding Pass for Alex Taylor
INSERT INTO boarding_passes (
    check_in_record_id, boarding_pass_number, barcode_data, electronic_ticket_number,
    boarding_time, gate_closing_time, boarding_group
)
SELECT cir.id, 'BP-998811-2026-0001', cir.barcode_payload, '001-98421049281',
       f.scheduled_departure_time - INTERVAL '40 MINUTES',
       f.scheduled_departure_time - INTERVAL '15 MINUTES',
       'GROUP 3'
FROM check_in_records cir
JOIN flights f ON f.id = cir.flight_id
WHERE cir.barcode_payload = 'M1TAYLOR/ALEX        EKL82M9 JFKLHRSF 0101 248Y020A0001 147'
ON CONFLICT (boarding_pass_number) DO NOTHING;
