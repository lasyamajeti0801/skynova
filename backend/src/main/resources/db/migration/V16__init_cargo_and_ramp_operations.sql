-- ==============================================================================
-- V16: Air Cargo Logistics, Unit Load Devices (ULD), Turnaround PTS & GSE Fleet
-- ==============================================================================

CREATE TABLE IF NOT EXISTS air_waybills (
    id BIGSERIAL PRIMARY KEY,
    awb_number VARCHAR(12) NOT NULL UNIQUE,
    flight_id BIGINT REFERENCES flights(id) ON DELETE SET NULL,
    origin_airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE RESTRICT,
    destination_airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE RESTRICT,
    shipper_name VARCHAR(150) NOT NULL,
    consignee_name VARCHAR(150) NOT NULL,
    pieces_count INT NOT NULL DEFAULT 1,
    gross_weight_kg NUMERIC(10,2) NOT NULL,
    chargeable_weight_kg NUMERIC(10,2) NOT NULL,
    declared_value_customs NUMERIC(12,2),
    nature_of_goods VARCHAR(255) NOT NULL,
    special_handling_code VARCHAR(50),
    awb_status VARCHAR(30) NOT NULL DEFAULT 'BOOKED',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_awb_flight ON air_waybills(flight_id);
CREATE INDEX idx_awb_status ON air_waybills(awb_status);
CREATE INDEX idx_awb_origin ON air_waybills(origin_airport_id);
CREATE INDEX idx_awb_dest ON air_waybills(destination_airport_id);

CREATE TABLE IF NOT EXISTS unit_load_devices (
    id BIGSERIAL PRIMARY KEY,
    uld_code VARCHAR(20) NOT NULL UNIQUE,
    uld_type VARCHAR(20) NOT NULL,
    owner_airline_id BIGINT NOT NULL REFERENCES airlines(id) ON DELETE CASCADE,
    tare_weight_kg NUMERIC(8,2) NOT NULL,
    max_gross_weight_kg NUMERIC(8,2) NOT NULL,
    current_airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE RESTRICT,
    current_location_ref VARCHAR(50),
    serviceability_status VARCHAR(20) NOT NULL DEFAULT 'SERVICEABLE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_uld_airport ON unit_load_devices(current_airport_id);
CREATE INDEX idx_uld_airline ON unit_load_devices(owner_airline_id);

CREATE TABLE IF NOT EXISTS cargo_uld_manifest_items (
    id BIGSERIAL PRIMARY KEY,
    uld_id BIGINT NOT NULL REFERENCES unit_load_devices(id) ON DELETE CASCADE,
    awb_id BIGINT NOT NULL REFERENCES air_waybills(id) ON DELETE CASCADE,
    loaded_pieces INT NOT NULL,
    loaded_weight_kg NUMERIC(10,2) NOT NULL,
    compartment_position VARCHAR(20),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_manifest_uld ON cargo_uld_manifest_items(uld_id);
CREATE INDEX idx_manifest_awb ON cargo_uld_manifest_items(awb_id);

CREATE TABLE IF NOT EXISTS aircraft_turnaround_schedules (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    turnaround_target_minutes INT NOT NULL DEFAULT 45,
    chocks_on_time TIMESTAMP WITH TIME ZONE,
    chocks_off_time TIMESTAMP WITH TIME ZONE,
    debarkation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    refueling_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    catering_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    cleaning_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    baggage_cargo_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    boarding_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    critical_path_delay_reason VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_pts_flight ON aircraft_turnaround_schedules(flight_id);

CREATE TABLE IF NOT EXISTS ground_support_equipment (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    gse_code VARCHAR(30) NOT NULL UNIQUE,
    equipment_type VARCHAR(30) NOT NULL,
    fuel_battery_percent INT NOT NULL DEFAULT 100,
    telematics_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    assigned_gate VARCHAR(20),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_gse_airport ON ground_support_equipment(airport_id);

CREATE TABLE IF NOT EXISTS aircraft_deicing_logs (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    deice_bay VARCHAR(30) NOT NULL,
    fluid_type VARCHAR(20) NOT NULL,
    fluid_mix_ratio VARCHAR(20) NOT NULL,
    application_start_time TIMESTAMP WITH TIME ZONE NOT NULL,
    application_end_time TIMESTAMP WITH TIME ZONE NOT NULL,
    holdover_time_minutes INT NOT NULL DEFAULT 45,
    holdover_expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    technician_signature VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_deicing_flight ON aircraft_deicing_logs(flight_id);

-- Seed Air Cargo Waybills
INSERT INTO air_waybills (awb_number, origin_airport_id, destination_airport_id, shipper_name, consignee_name, pieces_count, gross_weight_kg, chargeable_weight_kg, nature_of_goods, special_handling_code, awb_status)
SELECT '176-84920193', o.id, d.id, 'Global BioPharma Corp', 'MediHealth Distribution UK', 12, 450.00, 520.00, 'Temperature-Controlled Vaccines (+2C to +8C)', 'PIL', 'BOOKED'
FROM airports o, airports d WHERE o.iata_code = 'JFK' AND d.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO air_waybills (awb_number, origin_airport_id, destination_airport_id, shipper_name, consignee_name, pieces_count, gross_weight_kg, chargeable_weight_kg, nature_of_goods, special_handling_code, awb_status)
SELECT '176-93018241', o.id, d.id, 'Silicon Precision Optics Ltd', 'AeroDefence Europe', 4, 180.50, 240.00, 'Avionics Gyro Sensors and Laser Reflectors', 'VAL', 'RECEIVED_AT_TERMINAL'
FROM airports o, airports d WHERE o.iata_code = 'JFK' AND d.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed Unit Load Devices (ULD)
INSERT INTO unit_load_devices (uld_code, uld_type, owner_airline_id, tare_weight_kg, max_gross_weight_kg, current_airport_id, current_location_ref, serviceability_status)
SELECT 'AKE28401AA', 'AKE_LD3', a.id, 82.00, 1588.00, ap.id, 'JFK Cargo Terminal Bay 3', 'SERVICEABLE'
FROM airlines a, airports ap WHERE a.iata_code = 'AA' AND ap.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO unit_load_devices (uld_code, uld_type, owner_airline_id, tare_weight_kg, max_gross_weight_kg, current_airport_id, current_location_ref, serviceability_status)
SELECT 'PMC72910BA', 'PMC_PALLET', a.id, 110.00, 6804.00, ap.id, 'JFK Ramp Stand B12', 'SERVICEABLE'
FROM airlines a, airports ap WHERE a.iata_code = 'BA' AND ap.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed Ground Support Equipment (GSE)
INSERT INTO ground_support_equipment (airport_id, gse_code, equipment_type, fuel_battery_percent, telematics_status, assigned_gate)
SELECT a.id, 'TUG-HYD-04', 'PUSHBACK_TUG', 92, 'AVAILABLE', 'Gate A1'
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO ground_support_equipment (airport_id, gse_code, equipment_type, fuel_battery_percent, telematics_status, assigned_gate)
SELECT a.id, 'BELT-ELEC-12', 'BELT_LOADER', 84, 'AVAILABLE', 'Gate A2'
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO ground_support_equipment (airport_id, gse_code, equipment_type, fuel_battery_percent, telematics_status, assigned_gate)
SELECT a.id, 'DEICE-RIG-02', 'DEICING_RIG', 98, 'AVAILABLE', 'Deicing Pad B'
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;
