-- ==============================================================================
-- V19: Standard Instrument Departures (SID) & Standard Terminal Arrivals (STAR)
-- ==============================================================================

CREATE TABLE IF NOT EXISTS navigation_procedures (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    procedure_name VARCHAR(50) NOT NULL,
    procedure_type VARCHAR(30) NOT NULL,
    runway_identifier VARCHAR(10) NOT NULL,
    transition_altitude_feet INT NOT NULL DEFAULT 18000,
    initial_assigned_altitude INT NOT NULL DEFAULT 5000,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_airport_proc UNIQUE(airport_id, procedure_name, procedure_type, runway_identifier)
);

CREATE INDEX idx_proc_airport ON navigation_procedures(airport_id);

CREATE TABLE IF NOT EXISTS navigation_procedure_waypoints (
    id BIGSERIAL PRIMARY KEY,
    procedure_id BIGINT NOT NULL REFERENCES navigation_procedures(id) ON DELETE CASCADE,
    sequence_number INT NOT NULL,
    fix_identifier VARCHAR(10) NOT NULL,
    latitude NUMERIC(10,7) NOT NULL,
    longitude NUMERIC(10,7) NOT NULL,
    altitude_constraint_feet INT,
    speed_limit_knots INT,
    is_flyover_fix BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_waypoint_proc ON navigation_procedure_waypoints(procedure_id);

-- Seed JFK SID: BETTE SIX (04L)
INSERT INTO navigation_procedures (airport_id, procedure_name, procedure_type, runway_identifier, transition_altitude_feet, initial_assigned_altitude)
SELECT a.id, 'BETTE6', 'SID', '04L', 18000, 5000
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 1, 'DER04L', 40.6480000, -73.7800000, 1500, 200, TRUE
FROM navigation_procedures p WHERE p.procedure_name = 'BETTE6' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 2, 'COATE', 40.7100000, -73.6500000, 3000, 250, FALSE
FROM navigation_procedures p WHERE p.procedure_name = 'BETTE6' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 3, 'BETTE', 40.8200000, -73.4200000, 5000, 250, FALSE
FROM navigation_procedures p WHERE p.procedure_name = 'BETTE6' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed JFK STAR: LENDY SIX (22L/R)
INSERT INTO navigation_procedures (airport_id, procedure_name, procedure_type, runway_identifier, transition_altitude_feet, initial_assigned_altitude)
SELECT a.id, 'LENDY6', 'STAR', '22R', 18000, 4000
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 1, 'LENDY', 41.0500000, -74.1200000, 19000, 280, FALSE
FROM navigation_procedures p WHERE p.procedure_name = 'LENDY6' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 2, 'IGNIS', 40.8500000, -73.9500000, 8000, 240, FALSE
FROM navigation_procedures p WHERE p.procedure_name = 'LENDY6' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 3, 'KENNE', 40.7200000, -73.8400000, 4000, 210, FALSE
FROM navigation_procedures p WHERE p.procedure_name = 'LENDY6' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed LHR SID: COMPTON ONE (27R)
INSERT INTO navigation_procedures (airport_id, procedure_name, procedure_type, runway_identifier, transition_altitude_feet, initial_assigned_altitude)
SELECT a.id, 'CPT1J', 'SID', '27R', 6000, 6000
FROM airports a WHERE a.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 1, 'LON27R', 51.4720000, -0.4700000, 1200, 185, TRUE
FROM navigation_procedures p WHERE p.procedure_name = 'CPT1J' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 2, 'D115J', 51.4900000, -0.6500000, 4000, 250, FALSE
FROM navigation_procedures p WHERE p.procedure_name = 'CPT1J' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO navigation_procedure_waypoints (procedure_id, sequence_number, fix_identifier, latitude, longitude, altitude_constraint_feet, speed_limit_knots, is_flyover_fix)
SELECT p.id, 3, 'CPT', 51.4910000, -1.2200000, 6000, 250, FALSE
FROM navigation_procedures p WHERE p.procedure_name = 'CPT1J' LIMIT 1
ON CONFLICT DO NOTHING;
