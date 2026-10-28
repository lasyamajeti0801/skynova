-- ==============================================================================
-- V18: Advanced Surface Movement Guidance & Control System (A-SMGCS)
-- ==============================================================================

CREATE TABLE IF NOT EXISTS aerodrome_surface_nodes (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    node_identifier VARCHAR(40) NOT NULL,
    node_type VARCHAR(30) NOT NULL,
    latitude NUMERIC(10,7) NOT NULL,
    longitude NUMERIC(10,7) NOT NULL,
    is_cat3_stopbar_equipped BOOLEAN NOT NULL DEFAULT FALSE,
    is_stopbar_illuminated BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_airport_node UNIQUE(airport_id, node_identifier)
);

CREATE INDEX idx_surface_node_airport ON aerodrome_surface_nodes(airport_id);

CREATE TABLE IF NOT EXISTS aerodrome_taxi_clearances (
    id BIGSERIAL PRIMARY KEY,
    clearance_code VARCHAR(30) NOT NULL UNIQUE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    origin_node VARCHAR(50) NOT NULL,
    destination_node VARCHAR(50) NOT NULL,
    routing_path VARCHAR(255) NOT NULL,
    assigned_transponder_mode_s VARCHAR(10) NOT NULL,
    assigned_pushback_heading INT,
    clearance_status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    controller_callsign VARCHAR(30) NOT NULL DEFAULT 'GROUND CONTROL',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_taxi_flight ON aerodrome_taxi_clearances(flight_id);

-- Seed A-SMGCS nodes for JFK
INSERT INTO aerodrome_surface_nodes (airport_id, node_identifier, node_type, latitude, longitude, is_cat3_stopbar_equipped, is_stopbar_illuminated)
SELECT a.id, 'JFK-STAND-T4-B22', 'GATE_STAND', 40.6437100, -73.7820100, FALSE, FALSE
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO aerodrome_surface_nodes (airport_id, node_identifier, node_type, latitude, longitude, is_cat3_stopbar_equipped, is_stopbar_illuminated)
SELECT a.id, 'JFK-TWY-AL-INT-B', 'TAXIWAY_INTERSECTION', 40.6445000, -73.7832000, FALSE, FALSE
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO aerodrome_surface_nodes (airport_id, node_identifier, node_type, latitude, longitude, is_cat3_stopbar_equipped, is_stopbar_illuminated)
SELECT a.id, 'JFK-HOLD-RWY-04L-K', 'RUNWAY_HOLDING_POINT', 40.6462000, -73.7856000, TRUE, TRUE
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO aerodrome_surface_nodes (airport_id, node_identifier, node_type, latitude, longitude, is_cat3_stopbar_equipped, is_stopbar_illuminated)
SELECT a.id, 'JFK-LINEUP-RWY-04L', 'RUNWAY_ENTRY', 40.6471000, -73.7869000, TRUE, FALSE
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed A-SMGCS nodes for LHR
INSERT INTO aerodrome_surface_nodes (airport_id, node_identifier, node_type, latitude, longitude, is_cat3_stopbar_equipped, is_stopbar_illuminated)
SELECT a.id, 'LHR-STAND-T5-508', 'GATE_STAND', 51.4700200, -0.4542900, FALSE, FALSE
FROM airports a WHERE a.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO aerodrome_surface_nodes (airport_id, node_identifier, node_type, latitude, longitude, is_cat3_stopbar_equipped, is_stopbar_illuminated)
SELECT a.id, 'LHR-TWY-A-HOLD-27R', 'RUNWAY_HOLDING_POINT', 51.4725000, -0.4589000, TRUE, TRUE
FROM airports a WHERE a.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO aerodrome_surface_nodes (airport_id, node_identifier, node_type, latitude, longitude, is_cat3_stopbar_equipped, is_stopbar_illuminated)
SELECT a.id, 'LHR-LINEUP-RWY-27R', 'RUNWAY_ENTRY', 51.4731000, -0.4601000, TRUE, FALSE
FROM airports a WHERE a.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed sample initial taxi clearance
INSERT INTO aerodrome_taxi_clearances (clearance_code, flight_id, origin_node, destination_node, routing_path, assigned_transponder_mode_s, assigned_pushback_heading, clearance_status, controller_callsign)
SELECT 'TXC-2026-0001', f.id, 'JFK-STAND-T4-B22', 'JFK-HOLD-RWY-04L-K', 'STAND B22 -> TWY ALPHA -> TWY KILO -> HOLD 04L', '4721', 220, 'ISSUED', 'JFK GROUND (121.9)'
FROM flights f LIMIT 1
ON CONFLICT DO NOTHING;
