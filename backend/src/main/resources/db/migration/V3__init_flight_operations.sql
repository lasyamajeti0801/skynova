-- ==============================================================================
-- V3: Flight Routes, Flight Schedules, Conflict Prevention & Turnarounds
-- ==============================================================================

-- 1. Routes Table
CREATE TABLE IF NOT EXISTS routes (
    id BIGSERIAL PRIMARY KEY,
    airline_id BIGINT NOT NULL REFERENCES airlines(id) ON DELETE RESTRICT,
    origin_airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE RESTRICT,
    destination_airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE RESTRICT,
    distance_km INT NOT NULL,
    estimated_duration_minutes INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_airline_route UNIQUE (airline_id, origin_airport_id, destination_airport_id),
    CONSTRAINT chk_route_different_airports CHECK (origin_airport_id <> destination_airport_id),
    CONSTRAINT chk_route_positive_distance CHECK (distance_km > 0),
    CONSTRAINT chk_route_positive_duration CHECK (estimated_duration_minutes > 0)
);

CREATE INDEX idx_routes_airline ON routes(airline_id);
CREATE INDEX idx_routes_origin ON routes(origin_airport_id);
CREATE INDEX idx_routes_destination ON routes(destination_airport_id);

-- 2. Flights Table
CREATE TABLE IF NOT EXISTS flights (
    id BIGSERIAL PRIMARY KEY,
    flight_number VARCHAR(10) NOT NULL,
    airline_id BIGINT NOT NULL REFERENCES airlines(id) ON DELETE RESTRICT,
    route_id BIGINT NOT NULL REFERENCES routes(id) ON DELETE RESTRICT,
    aircraft_id BIGINT NOT NULL REFERENCES aircraft(id) ON DELETE RESTRICT,
    departure_gate_id BIGINT REFERENCES gates(id) ON DELETE SET NULL,
    arrival_gate_id BIGINT REFERENCES gates(id) ON DELETE SET NULL,
    departure_runway_id BIGINT REFERENCES runways(id) ON DELETE SET NULL,
    arrival_runway_id BIGINT REFERENCES runways(id) ON DELETE SET NULL,
    scheduled_departure_time TIMESTAMP WITH TIME ZONE NOT NULL,
    scheduled_arrival_time TIMESTAMP WITH TIME ZONE NOT NULL,
    actual_departure_time TIMESTAMP WITH TIME ZONE,
    actual_arrival_time TIMESTAMP WITH TIME ZONE,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    delay_minutes INT NOT NULL DEFAULT 0,
    delay_reason VARCHAR(30),
    cancellation_reason VARCHAR(255),
    base_fare NUMERIC(10, 2) NOT NULL,
    economy_seats_available INT NOT NULL DEFAULT 0,
    business_seats_available INT NOT NULL DEFAULT 0,
    first_class_seats_available INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_flight_number_dep_time UNIQUE (flight_number, scheduled_departure_time),
    CONSTRAINT chk_flight_schedule_order CHECK (scheduled_arrival_time > scheduled_departure_time),
    CONSTRAINT chk_flight_positive_fare CHECK (base_fare >= 0)
);

CREATE INDEX idx_flights_number ON flights(flight_number);
CREATE INDEX idx_flights_route ON flights(route_id);
CREATE INDEX idx_flights_aircraft ON flights(aircraft_id);
CREATE INDEX idx_flights_status ON flights(status);
CREATE INDEX idx_flights_departure_time ON flights(scheduled_departure_time);
CREATE INDEX idx_flights_arrival_time ON flights(scheduled_arrival_time);
CREATE INDEX idx_flights_dep_gate ON flights(departure_gate_id);
CREATE INDEX idx_flights_arr_gate ON flights(arrival_gate_id);

-- 3. Flight Status Events (State machine transition log)
CREATE TABLE IF NOT EXISTS flight_status_events (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    from_status VARCHAR(20),
    to_status VARCHAR(20) NOT NULL,
    changed_by VARCHAR(120),
    remarks VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_flight_events_flight ON flight_status_events(flight_id);

-- 4. Flight Turnarounds (Ramp logistics & turnaround milestones)
CREATE TABLE IF NOT EXISTS flight_turnarounds (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL UNIQUE REFERENCES flights(id) ON DELETE CASCADE,
    aircraft_id BIGINT NOT NULL REFERENCES aircraft(id) ON DELETE RESTRICT,
    gate_id BIGINT REFERENCES gates(id) ON DELETE SET NULL,
    target_departure_time TIMESTAMP WITH TIME ZONE NOT NULL,
    cleaning_completed BOOLEAN NOT NULL DEFAULT FALSE,
    refueling_completed BOOLEAN NOT NULL DEFAULT FALSE,
    catering_completed BOOLEAN NOT NULL DEFAULT FALSE,
    baggage_loaded BOOLEAN NOT NULL DEFAULT FALSE,
    boarding_commenced BOOLEAN NOT NULL DEFAULT FALSE,
    turnaround_notes VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_turnarounds_flight ON flight_turnarounds(flight_id);
CREATE INDEX idx_turnarounds_aircraft ON flight_turnarounds(aircraft_id);

-- ==============================================================================
-- Realistic Operational Seed Data
-- ==============================================================================

-- Seed Popular Intercontinental Routes
INSERT INTO routes (airline_id, origin_airport_id, destination_airport_id, distance_km, estimated_duration_minutes, status)
SELECT a.id, orig.id, dest.id, 5540, 420, 'ACTIVE'
FROM airlines a, airports orig, airports dest
WHERE a.iata_code = 'SF' AND orig.iata_code = 'JFK' AND dest.iata_code = 'LHR'
ON CONFLICT DO NOTHING;

INSERT INTO routes (airline_id, origin_airport_id, destination_airport_id, distance_km, estimated_duration_minutes, status)
SELECT a.id, orig.id, dest.id, 5540, 450, 'ACTIVE'
FROM airlines a, airports orig, airports dest
WHERE a.iata_code = 'SF' AND orig.iata_code = 'LHR' AND dest.iata_code = 'JFK'
ON CONFLICT DO NOTHING;

INSERT INTO routes (airline_id, origin_airport_id, destination_airport_id, distance_km, estimated_duration_minutes, status)
SELECT a.id, orig.id, dest.id, 5840, 460, 'ACTIVE'
FROM airlines a, airports orig, airports dest
WHERE a.iata_code = 'SF' AND orig.iata_code = 'JFK' AND dest.iata_code = 'CDG'
ON CONFLICT DO NOTHING;

INSERT INTO routes (airline_id, origin_airport_id, destination_airport_id, distance_km, estimated_duration_minutes, status)
SELECT a.id, orig.id, dest.id, 5470, 410, 'ACTIVE'
FROM airlines a, airports orig, airports dest
WHERE a.iata_code = 'AG' AND orig.iata_code = 'LHR' AND dest.iata_code = 'DXB'
ON CONFLICT DO NOTHING;

INSERT INTO routes (airline_id, origin_airport_id, destination_airport_id, distance_km, estimated_duration_minutes, status)
SELECT a.id, orig.id, dest.id, 5300, 395, 'ACTIVE'
FROM airlines a, airports orig, airports dest
WHERE a.iata_code = 'TO' AND orig.iata_code = 'HND' AND dest.iata_code = 'SIN'
ON CONFLICT DO NOTHING;

-- Seed Scheduled Flights for Next 7 Days
-- Flight 1: SkyFlow SF101 (JFK -> LHR)
INSERT INTO flights (
    flight_number, airline_id, route_id, aircraft_id,
    departure_gate_id, arrival_gate_id, departure_runway_id, arrival_runway_id,
    scheduled_departure_time, scheduled_arrival_time,
    status, base_fare, economy_seats_available, business_seats_available, first_class_seats_available
)
SELECT
    'SF101',
    a.id,
    r.id,
    ac.id,
    g_dep.id,
    g_arr.id,
    rw_dep.id,
    rw_arr.id,
    CURRENT_TIMESTAMP + INTERVAL '12 HOURS',
    CURRENT_TIMESTAMP + INTERVAL '19 HOURS',
    'SCHEDULED',
    520.00,
    180,
    36,
    8
FROM airlines a
JOIN routes r ON r.airline_id = a.id
JOIN airports orig ON r.origin_airport_id = orig.id AND orig.iata_code = 'JFK'
JOIN airports dest ON r.destination_airport_id = dest.id AND dest.iata_code = 'LHR'
JOIN aircraft ac ON ac.registration_number = 'N789SF'
LEFT JOIN gates g_dep ON g_dep.gate_number = 'A1'
LEFT JOIN gates g_arr ON g_arr.gate_number = 'A10'
LEFT JOIN runways rw_dep ON rw_dep.runway_identifier = '04L/22R'
LEFT JOIN runways rw_arr ON rw_arr.runway_identifier = '09L/27R'
WHERE a.iata_code = 'SF'
ON CONFLICT DO NOTHING;

-- Flight 2: AeroGlobal AG205 (LHR -> DXB)
INSERT INTO flights (
    flight_number, airline_id, route_id, aircraft_id,
    departure_gate_id, departure_runway_id,
    scheduled_departure_time, scheduled_arrival_time,
    status, base_fare, economy_seats_available, business_seats_available, first_class_seats_available
)
SELECT
    'AG205',
    a.id,
    r.id,
    ac.id,
    g_dep.id,
    rw_dep.id,
    CURRENT_TIMESTAMP + INTERVAL '1 DAY',
    CURRENT_TIMESTAMP + INTERVAL '1 DAY 7 HOURS',
    'SCHEDULED',
    640.00,
    220,
    42,
    12
FROM airlines a
JOIN routes r ON r.airline_id = a.id
JOIN airports orig ON r.origin_airport_id = orig.id AND orig.iata_code = 'LHR'
JOIN airports dest ON r.destination_airport_id = dest.id AND dest.iata_code = 'DXB'
JOIN aircraft ac ON ac.registration_number = 'G-AGXA'
LEFT JOIN gates g_dep ON g_dep.gate_number = 'B32'
LEFT JOIN runways rw_dep ON rw_dep.runway_identifier = '09R/27L'
WHERE a.iata_code = 'AG'
ON CONFLICT DO NOTHING;

-- Seed Turnaround Tracker for SF101
INSERT INTO flight_turnarounds (
    flight_id, aircraft_id, gate_id, target_departure_time,
    cleaning_completed, refueling_completed, catering_completed, baggage_loaded, boarding_commenced
)
SELECT
    f.id,
    f.aircraft_id,
    f.departure_gate_id,
    f.scheduled_departure_time,
    TRUE,
    TRUE,
    FALSE,
    FALSE,
    FALSE
FROM flights f
WHERE f.flight_number = 'SF101'
ON CONFLICT DO NOTHING;
