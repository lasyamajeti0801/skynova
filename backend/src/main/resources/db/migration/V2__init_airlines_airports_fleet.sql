-- ==============================================================================
-- V2: Airport Facilities, Airline Profiles, Fleet Models, Aircraft & Seat Maps
-- ==============================================================================

-- 1. Airports Table
CREATE TABLE IF NOT EXISTS airports (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    iata_code CHAR(3) NOT NULL UNIQUE,
    icao_code CHAR(4) NOT NULL UNIQUE,
    city VARCHAR(60) NOT NULL,
    country VARCHAR(60) NOT NULL,
    timezone VARCHAR(50) NOT NULL,
    latitude NUMERIC(9, 6),
    longitude NUMERIC(9, 6),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_airports_iata ON airports(iata_code);
CREATE INDEX idx_airports_city ON airports(city);

-- 2. Terminals Table
CREATE TABLE IF NOT EXISTS terminals (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_airport_terminal UNIQUE (airport_id, name)
);

CREATE INDEX idx_terminals_airport ON terminals(airport_id);

-- 3. Gates Table
CREATE TABLE IF NOT EXISTS gates (
    id BIGSERIAL PRIMARY KEY,
    terminal_id BIGINT NOT NULL REFERENCES terminals(id) ON DELETE CASCADE,
    gate_number VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_terminal_gate UNIQUE (terminal_id, gate_number)
);

CREATE INDEX idx_gates_terminal ON gates(terminal_id);
CREATE INDEX idx_gates_status ON gates(status);

-- 4. Runways Table
CREATE TABLE IF NOT EXISTS runways (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    runway_identifier VARCHAR(10) NOT NULL,
    length_meters INT NOT NULL,
    surface_type VARCHAR(50) NOT NULL DEFAULT 'ASPHALT',
    status VARCHAR(20) NOT NULL DEFAULT 'OPERATIONAL',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_airport_runway UNIQUE (airport_id, runway_identifier)
);

CREATE INDEX idx_runways_airport ON runways(airport_id);

-- 5. Runway Maintenance Windows
CREATE TABLE IF NOT EXISTS runway_maintenance_windows (
    id BIGSERIAL PRIMARY KEY,
    runway_id BIGINT NOT NULL REFERENCES runways(id) ON DELETE CASCADE,
    start_time TIMESTAMP WITH TIME ZONE NOT NULL,
    end_time TIMESTAMP WITH TIME ZONE NOT NULL,
    reason VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_runway_window_order CHECK (end_time > start_time)
);

CREATE INDEX idx_runway_maint_time ON runway_maintenance_windows(runway_id, start_time, end_time);

-- 6. Check-in Counters
CREATE TABLE IF NOT EXISTS check_in_counters (
    id BIGSERIAL PRIMARY KEY,
    terminal_id BIGINT NOT NULL REFERENCES terminals(id) ON DELETE CASCADE,
    counter_number VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_terminal_counter UNIQUE (terminal_id, counter_number)
);

-- 7. Airlines Table
CREATE TABLE IF NOT EXISTS airlines (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    iata_code CHAR(2) NOT NULL UNIQUE,
    icao_code CHAR(3) NOT NULL UNIQUE,
    callsign VARCHAR(60),
    country VARCHAR(60) NOT NULL,
    logo_url VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_airlines_iata ON airlines(iata_code);

-- 8. Airline Branches / Hub Stations
CREATE TABLE IF NOT EXISTS airline_branches (
    id BIGSERIAL PRIMARY KEY,
    airline_id BIGINT NOT NULL REFERENCES airlines(id) ON DELETE CASCADE,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    contact_phone VARCHAR(30),
    contact_email VARCHAR(120),
    station_manager VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_airline_airport_branch UNIQUE (airline_id, airport_id)
);

-- 9. Aircraft Models Table
CREATE TABLE IF NOT EXISTS aircraft_models (
    id BIGSERIAL PRIMARY KEY,
    model_name VARCHAR(60) NOT NULL UNIQUE,
    manufacturer VARCHAR(60) NOT NULL,
    seating_capacity INT NOT NULL,
    max_range_km INT NOT NULL,
    cruising_speed_kmh INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

-- 10. Physical Aircraft Fleet
CREATE TABLE IF NOT EXISTS aircraft (
    id BIGSERIAL PRIMARY KEY,
    airline_id BIGINT NOT NULL REFERENCES airlines(id) ON DELETE CASCADE,
    model_id BIGINT NOT NULL REFERENCES aircraft_models(id) ON DELETE RESTRICT,
    registration_number VARCHAR(20) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    manufacture_date DATE NOT NULL,
    total_flight_hours NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_aircraft_airline ON aircraft(airline_id);
CREATE INDEX idx_aircraft_status ON aircraft(status);
CREATE INDEX idx_aircraft_reg ON aircraft(registration_number);

-- 11. Aircraft Seats Layout
CREATE TABLE IF NOT EXISTS seats (
    id BIGSERIAL PRIMARY KEY,
    aircraft_id BIGINT NOT NULL REFERENCES aircraft(id) ON DELETE CASCADE,
    seat_number VARCHAR(6) NOT NULL,
    cabin_class VARCHAR(20) NOT NULL,
    seat_type VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_aircraft_seat UNIQUE (aircraft_id, seat_number)
);

CREATE INDEX idx_seats_aircraft_class ON seats(aircraft_id, cabin_class);

-- ==============================================================================
-- Realistic Seed Data
-- ==============================================================================

-- Seed Airports
INSERT INTO airports (name, iata_code, icao_code, city, country, timezone, latitude, longitude, status) VALUES
    ('John F. Kennedy International Airport', 'JFK', 'KJFK', 'New York', 'United States', 'America/New_York', 40.6413, -73.7781, 'ACTIVE'),
    ('London Heathrow Airport', 'LHR', 'EGLL', 'London', 'United Kingdom', 'Europe/London', 51.4700, -0.4543, 'ACTIVE'),
    ('Tokyo Haneda Airport', 'HND', 'RJTT', 'Tokyo', 'Japan', 'Asia/Tokyo', 35.5494, 139.7798, 'ACTIVE'),
    ('Dubai International Airport', 'DXB', 'OMDB', 'Dubai', 'United Arab Emirates', 'Asia/Dubai', 25.2532, 55.3657, 'ACTIVE'),
    ('Paris Charles de Gaulle Airport', 'CDG', 'LFPG', 'Paris', 'France', 'Europe/Paris', 49.0097, 2.5479, 'ACTIVE'),
    ('Singapore Changi Airport', 'SIN', 'WSSS', 'Singapore', 'Singapore', 'Asia/Singapore', 1.3644, 103.9915, 'ACTIVE'),
    ('Frankfurt am Main Airport', 'FRA', 'EDDF', 'Frankfurt', 'Germany', 'Europe/Berlin', 50.0379, 8.5622, 'ACTIVE')
ON CONFLICT (iata_code) DO NOTHING;

-- Seed Terminals & Gates for JFK
INSERT INTO terminals (airport_id, name, description)
SELECT id, 'Terminal 4', 'International and transcontinental operations'
FROM airports WHERE iata_code = 'JFK'
ON CONFLICT DO NOTHING;

INSERT INTO terminals (airport_id, name, description)
SELECT id, 'Terminal 7', 'British Airways & alliance flights'
FROM airports WHERE iata_code = 'JFK'
ON CONFLICT DO NOTHING;

INSERT INTO gates (terminal_id, gate_number, status)
SELECT t.id, g.num, 'AVAILABLE'
FROM terminals t, (VALUES ('A1'), ('A2'), ('A3'), ('B20'), ('B22'), ('B24')) AS g(num)
WHERE t.name = 'Terminal 4'
ON CONFLICT DO NOTHING;

-- Seed Runways for JFK
INSERT INTO runways (airport_id, runway_identifier, length_meters, surface_type, status)
SELECT id, '04L/22R', 3682, 'ASPHALT', 'OPERATIONAL' FROM airports WHERE iata_code = 'JFK'
ON CONFLICT DO NOTHING;

INSERT INTO runways (airport_id, runway_identifier, length_meters, surface_type, status)
SELECT id, '13R/31L', 4423, 'CONCRETE', 'OPERATIONAL' FROM airports WHERE iata_code = 'JFK'
ON CONFLICT DO NOTHING;

-- Seed Terminals & Gates for LHR
INSERT INTO terminals (airport_id, name, description)
SELECT id, 'Terminal 2', 'The Queen''s Terminal' FROM airports WHERE iata_code = 'LHR'
ON CONFLICT DO NOTHING;

INSERT INTO terminals (airport_id, name, description)
SELECT id, 'Terminal 5', 'Flagship international concourse' FROM airports WHERE iata_code = 'LHR'
ON CONFLICT DO NOTHING;

INSERT INTO gates (terminal_id, gate_number, status)
SELECT t.id, g.num, 'AVAILABLE'
FROM terminals t, (VALUES ('A10'), ('A11'), ('B32'), ('B34'), ('C52')) AS g(num)
WHERE t.name = 'Terminal 5'
ON CONFLICT DO NOTHING;

-- Seed Runways for LHR
INSERT INTO runways (airport_id, runway_identifier, length_meters, surface_type, status)
SELECT id, '09L/27R', 3902, 'ASPHALT', 'OPERATIONAL' FROM airports WHERE iata_code = 'LHR'
ON CONFLICT DO NOTHING;

INSERT INTO runways (airport_id, runway_identifier, length_meters, surface_type, status)
SELECT id, '09R/27L', 3660, 'ASPHALT', 'OPERATIONAL' FROM airports WHERE iata_code = 'LHR'
ON CONFLICT DO NOTHING;

-- Seed Airlines
INSERT INTO airlines (name, iata_code, icao_code, callsign, country, logo_url, status) VALUES
    ('SkyFlow Airways', 'SF', 'SKF', 'SKYFLOW', 'United States', 'https://assets.arams.com/airlines/skf.png', 'ACTIVE'),
    ('AeroGlobal Express', 'AG', 'AGX', 'AEROGLOBAL', 'United Kingdom', 'https://assets.arams.com/airlines/agx.png', 'ACTIVE'),
    ('TransOceanic Airlines', 'TO', 'TOA', 'OCEANIC', 'Japan', 'https://assets.arams.com/airlines/toa.png', 'ACTIVE')
ON CONFLICT (iata_code) DO NOTHING;

-- Seed Aircraft Models
INSERT INTO aircraft_models (model_name, manufacturer, seating_capacity, max_range_km, cruising_speed_kmh) VALUES
    ('Boeing 787-9 Dreamliner', 'Boeing', 290, 14140, 903),
    ('Airbus A350-900', 'Airbus', 315, 15000, 905),
    ('Airbus A321neo', 'Airbus', 180, 7400, 833),
    ('Boeing 777-300ER', 'Boeing', 396, 13650, 892)
ON CONFLICT (model_name) DO NOTHING;

-- Seed Physical Aircraft Fleet
INSERT INTO aircraft (airline_id, model_id, registration_number, status, manufacture_date, total_flight_hours)
SELECT a.id, m.id, 'N789SF', 'AVAILABLE', '2021-04-12', 3420.50
FROM airlines a, aircraft_models m
WHERE a.iata_code = 'SF' AND m.model_name = 'Boeing 787-9 Dreamliner'
ON CONFLICT (registration_number) DO NOTHING;

INSERT INTO aircraft (airline_id, model_id, registration_number, status, manufacture_date, total_flight_hours)
SELECT a.id, m.id, 'N321SF', 'AVAILABLE', '2022-09-18', 1845.20
FROM airlines a, aircraft_models m
WHERE a.iata_code = 'SF' AND m.model_name = 'Airbus A321neo'
ON CONFLICT (registration_number) DO NOTHING;

INSERT INTO aircraft (airline_id, model_id, registration_number, status, manufacture_date, total_flight_hours)
SELECT a.id, m.id, 'G-AGXA', 'AVAILABLE', '2020-11-05', 4120.00
FROM airlines a, aircraft_models m
WHERE a.iata_code = 'AG' AND m.model_name = 'Airbus A350-900'
ON CONFLICT (registration_number) DO NOTHING;

-- Seed Representative Seat Layout for Aircraft N789SF (Boeing 787-9)
-- Business Class: Rows 1-4 (1A, 1D, 1F, 1K)
INSERT INTO seats (aircraft_id, seat_number, cabin_class, seat_type)
SELECT ac.id, s.num, 'BUSINESS', s.stype
FROM aircraft ac, (VALUES
    ('1A', 'WINDOW'), ('1D', 'AISLE'), ('1F', 'AISLE'), ('1K', 'WINDOW'),
    ('2A', 'WINDOW'), ('2D', 'AISLE'), ('2F', 'AISLE'), ('2K', 'WINDOW'),
    ('3A', 'WINDOW'), ('3D', 'AISLE'), ('3F', 'AISLE'), ('3K', 'WINDOW'),
    ('4A', 'WINDOW'), ('4D', 'AISLE'), ('4F', 'AISLE'), ('4K', 'WINDOW')
) AS s(num, stype)
WHERE ac.registration_number = 'N789SF'
ON CONFLICT DO NOTHING;

-- Premium Economy: Rows 10-12 (10A, 10B, 10C, 10D, 10E, 10F, 10G)
INSERT INTO seats (aircraft_id, seat_number, cabin_class, seat_type)
SELECT ac.id, s.num, 'PREMIUM_ECONOMY', s.stype
FROM aircraft ac, (VALUES
    ('10A', 'WINDOW'), ('10B', 'MIDDLE'), ('10C', 'AISLE'), ('10D', 'AISLE'), ('10E', 'MIDDLE'), ('10F', 'AISLE'), ('10G', 'WINDOW'),
    ('11A', 'WINDOW'), ('11B', 'MIDDLE'), ('11C', 'AISLE'), ('11D', 'AISLE'), ('11E', 'MIDDLE'), ('11F', 'AISLE'), ('11G', 'WINDOW'),
    ('12A', 'WINDOW'), ('12B', 'MIDDLE'), ('12C', 'AISLE'), ('12D', 'AISLE'), ('12E', 'MIDDLE'), ('12F', 'AISLE'), ('12G', 'WINDOW')
) AS s(num, stype)
WHERE ac.registration_number = 'N789SF'
ON CONFLICT DO NOTHING;

-- Economy: Rows 20-25
INSERT INTO seats (aircraft_id, seat_number, cabin_class, seat_type)
SELECT ac.id, s.num, 'ECONOMY', s.stype
FROM aircraft ac, (VALUES
    ('20A', 'WINDOW'), ('20B', 'MIDDLE'), ('20C', 'AISLE'), ('20D', 'AISLE'), ('20E', 'MIDDLE'), ('20F', 'WINDOW'),
    ('21A', 'WINDOW'), ('21B', 'MIDDLE'), ('21C', 'AISLE'), ('21D', 'AISLE'), ('21E', 'MIDDLE'), ('21F', 'WINDOW'),
    ('22A', 'WINDOW'), ('22B', 'MIDDLE'), ('22C', 'AISLE'), ('22D', 'AISLE'), ('22E', 'MIDDLE'), ('22F', 'WINDOW'),
    ('23A', 'WINDOW'), ('23B', 'MIDDLE'), ('23C', 'AISLE'), ('23D', 'AISLE'), ('23E', 'MIDDLE'), ('23F', 'WINDOW'),
    ('24A', 'EMERGENCY_EXIT'), ('24B', 'EMERGENCY_EXIT'), ('24C', 'EMERGENCY_EXIT'), ('24D', 'EMERGENCY_EXIT'), ('24E', 'EMERGENCY_EXIT'), ('24F', 'EMERGENCY_EXIT'),
    ('25A', 'WINDOW'), ('25B', 'MIDDLE'), ('25C', 'AISLE'), ('25D', 'AISLE'), ('25E', 'MIDDLE'), ('25F', 'WINDOW')
) AS s(num, stype)
WHERE ac.registration_number = 'N789SF'
ON CONFLICT DO NOTHING;
