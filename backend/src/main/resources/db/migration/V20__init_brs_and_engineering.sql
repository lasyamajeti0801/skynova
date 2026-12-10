-- ==============================================================================
-- V20: IATA Res 753 Baggage Reconciliation System (BRS) & Technical Logbook
-- ==============================================================================

CREATE TABLE IF NOT EXISTS baggage_tracking_scan_events (
    id BIGSERIAL PRIMARY KEY,
    baggage_id BIGINT NOT NULL REFERENCES baggage(id) ON DELETE CASCADE,
    tracking_checkpoint VARCHAR(40) NOT NULL,
    scanner_device_id VARCHAR(30) NOT NULL,
    scan_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    location_ref VARCHAR(100) NOT NULL,
    is_security_cleared BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_brs_baggage ON baggage_tracking_scan_events(baggage_id);

CREATE TABLE IF NOT EXISTS security_screening_lanes (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    lane_identifier VARCHAR(30) NOT NULL,
    eds_scanner_model VARCHAR(60) NOT NULL,
    screening_throughput_bags_per_hour INT NOT NULL DEFAULT 450,
    is_operational BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_screening_lane UNIQUE(airport_id, lane_identifier)
);

CREATE INDEX idx_screening_airport ON security_screening_lanes(airport_id);

CREATE TABLE IF NOT EXISTS aircraft_tech_log_entries (
    id BIGSERIAL PRIMARY KEY,
    aircraft_id BIGINT NOT NULL REFERENCES aircraft(id) ON DELETE CASCADE,
    log_number VARCHAR(30) NOT NULL UNIQUE,
    flight_id BIGINT REFERENCES flights(id) ON DELETE SET NULL,
    defect_description TEXT NOT NULL,
    mel_item_reference VARCHAR(30),
    mel_rectification_category VARCHAR(10),
    corrective_action_taken TEXT,
    licensed_engineer_license_number VARCHAR(30),
    is_deferral_open BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_techlog_aircraft ON aircraft_tech_log_entries(aircraft_id);

CREATE TABLE IF NOT EXISTS aircraft_rotable_parts (
    id BIGSERIAL PRIMARY KEY,
    part_number VARCHAR(40) NOT NULL,
    serial_number VARCHAR(40) NOT NULL UNIQUE,
    part_name VARCHAR(100) NOT NULL,
    current_installed_aircraft_id BIGINT REFERENCES aircraft(id) ON DELETE SET NULL,
    flight_hours_accumulated NUMERIC(8,1) NOT NULL DEFAULT 0.0,
    flight_cycles_accumulated INT NOT NULL DEFAULT 0,
    time_before_overhaul_hours INT NOT NULL DEFAULT 15000,
    serviceability_status VARCHAR(25) NOT NULL DEFAULT 'SERVICEABLE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_part_aircraft ON aircraft_rotable_parts(current_installed_aircraft_id);

-- Seed screening lanes for JFK & LHR
INSERT INTO security_screening_lanes (airport_id, lane_identifier, eds_scanner_model, screening_throughput_bags_per_hour)
SELECT a.id, 'JFK-T4-EDS-01', 'Smiths Detection CTX 9800 DSi Computed Tomography', 550
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO security_screening_lanes (airport_id, lane_identifier, eds_scanner_model, screening_throughput_bags_per_hour)
SELECT a.id, 'JFK-T4-EDS-02', 'L3Harris ClearScan Multi-View Advanced X-Ray', 500
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO security_screening_lanes (airport_id, lane_identifier, eds_scanner_model, screening_throughput_bags_per_hour)
SELECT a.id, 'LHR-T5-EDS-NORTH-01', 'Smiths Detection HI-SCAN 10080 EDX-2is', 600
FROM airports a WHERE a.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed Rotable Parts
INSERT INTO aircraft_rotable_parts (part_number, serial_number, part_name, current_installed_aircraft_id, flight_hours_accumulated, flight_cycles_accumulated, time_before_overhaul_hours)
SELECT 'CFM-LEAP-1B-ENG1', 'SN-LEAP-98124', 'CFM International LEAP-1B High-Bypass Turbofan', a.id, 4120.5, 1840, 20000
FROM aircraft a LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO aircraft_rotable_parts (part_number, serial_number, part_name, current_installed_aircraft_id, flight_hours_accumulated, flight_cycles_accumulated, time_before_overhaul_hours)
SELECT 'HONEYWELL-APU-131', 'SN-APU-44021', 'Honeywell 131-9B Auxiliary Power Unit Gas Turbine', a.id, 2810.0, 3100, 12000
FROM aircraft a LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed Sample Tech Log Entry
INSERT INTO aircraft_tech_log_entries (aircraft_id, log_number, defect_description, mel_item_reference, mel_rectification_category, corrective_action_taken, licensed_engineer_license_number, is_deferral_open)
SELECT a.id, 'TL-2026-0001', 'Center fuel tank scavenger pump intermittent low pressure indication on EICAS', 'MEL 28-22-01', 'CAT_C', 'Bypassed per MEL 28-22-01 procedure. Placed placard on captain maintenance panel.', 'AME-FAA-6819241', TRUE
FROM aircraft a LIMIT 1
ON CONFLICT DO NOTHING;
