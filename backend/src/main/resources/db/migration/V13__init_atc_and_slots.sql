-- ==============================================================================
-- V13: Air Traffic Control (ATC) Ground Movement, Apron Radar, and Slot Coordination
-- ==============================================================================

CREATE TABLE IF NOT EXISTS airport_taxiway_nodes (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    node_identifier VARCHAR(20) NOT NULL,
    node_type VARCHAR(30) NOT NULL,
    latitude NUMERIC(10,6) NOT NULL,
    longitude NUMERIC(10,6) NOT NULL,
    connected_node_ids TEXT,
    max_wingspan_meters NUMERIC(5,2) DEFAULT 80.0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_airport_node UNIQUE (airport_id, node_identifier)
);

CREATE INDEX idx_twy_airport ON airport_taxiway_nodes(airport_id);
CREATE INDEX idx_twy_type ON airport_taxiway_nodes(node_type);

CREATE TABLE IF NOT EXISTS apron_movement_clearances (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    clearance_type VARCHAR(30) NOT NULL,
    assigned_route VARCHAR(255) NOT NULL,
    issued_by_controller VARCHAR(50) NOT NULL,
    assigned_frequency VARCHAR(15) NOT NULL DEFAULT '121.900 MHz',
    transponder_squawk VARCHAR(4) NOT NULL DEFAULT '4721',
    status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    issued_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_clearance_flight ON apron_movement_clearances(flight_id);
CREATE INDEX idx_clearance_status ON apron_movement_clearances(status);

CREATE TABLE IF NOT EXISTS acdm_milestones (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL UNIQUE REFERENCES flights(id) ON DELETE CASCADE,
    sobt TIMESTAMP WITH TIME ZONE NOT NULL,
    eobt TIMESTAMP WITH TIME ZONE,
    tobt TIMESTAMP WITH TIME ZONE,
    tsat TIMESTAMP WITH TIME ZONE,
    ttot TIMESTAMP WITH TIME ZONE,
    asat TIMESTAMP WITH TIME ZONE,
    aobt TIMESTAMP WITH TIME ZONE,
    atot TIMESTAMP WITH TIME ZONE,
    taxi_out_duration_minutes INT DEFAULT 15,
    deicing_required BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_acdm_flight ON acdm_milestones(flight_id);

CREATE TABLE IF NOT EXISTS airport_slot_allocations (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    airline_id BIGINT NOT NULL REFERENCES airlines(id) ON DELETE CASCADE,
    slot_time TIME NOT NULL,
    movement_type VARCHAR(20) NOT NULL,
    season VARCHAR(10) NOT NULL,
    historical_precedence BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ALLOCATED',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_slot_airport ON airport_slot_allocations(airport_id);
CREATE INDEX idx_slot_airline ON airport_slot_allocations(airline_id);

-- Seed Sample Airport Taxiway Surface Grid (JFK Airport)
INSERT INTO airport_taxiway_nodes (airport_id, node_identifier, node_type, latitude, longitude, max_wingspan_meters)
SELECT a.id, 'RAMP-T4', 'APRON_INTERSECTION', 40.641300, -73.778100, 80.0
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO airport_taxiway_nodes (airport_id, node_identifier, node_type, latitude, longitude, max_wingspan_meters)
SELECT a.id, 'TWY-ALPHA', 'APRON_INTERSECTION', 40.642500, -73.779500, 80.0
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO airport_taxiway_nodes (airport_id, node_identifier, node_type, latitude, longitude, max_wingspan_meters)
SELECT a.id, 'HOLD-22R', 'HOLDING_POINT', 40.644100, -73.782000, 80.0
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO airport_taxiway_nodes (airport_id, node_identifier, node_type, latitude, longitude, max_wingspan_meters)
SELECT a.id, 'RWY-22R-ENTRY', 'RUNWAY_ENTRY', 40.645500, -73.784000, 80.0
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;
