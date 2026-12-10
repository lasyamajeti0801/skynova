-- ==============================================================================
-- V17: Private Jet Charter Operations & Green Aviation Sustainability (SAF)
-- ==============================================================================

CREATE TABLE IF NOT EXISTS charter_aircraft (
    id BIGSERIAL PRIMARY KEY,
    tail_number VARCHAR(15) NOT NULL UNIQUE,
    aircraft_model VARCHAR(50) NOT NULL,
    cabin_seating_capacity INT NOT NULL DEFAULT 14,
    hourly_charter_rate NUMERIC(10,2) NOT NULL DEFAULT 9500.00,
    range_nautical_miles INT NOT NULL DEFAULT 7500,
    home_base_airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE RESTRICT,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_charter_base ON charter_aircraft(home_base_airport_id);

CREATE TABLE IF NOT EXISTS charter_quotes (
    id BIGSERIAL PRIMARY KEY,
    quote_number VARCHAR(25) NOT NULL UNIQUE,
    client_name VARCHAR(150) NOT NULL,
    client_email VARCHAR(150) NOT NULL,
    charter_aircraft_id BIGINT NOT NULL REFERENCES charter_aircraft(id) ON DELETE RESTRICT,
    departure_airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE RESTRICT,
    arrival_airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE RESTRICT,
    flight_date DATE NOT NULL,
    flight_hours_estimated NUMERIC(4,1) NOT NULL,
    base_charter_cost NUMERIC(12,2) NOT NULL,
    fbo_handling_fees NUMERIC(10,2) NOT NULL,
    gourmet_catering_fees NUMERIC(10,2) NOT NULL,
    total_charter_price NUMERIC(12,2) NOT NULL,
    quote_status VARCHAR(20) NOT NULL DEFAULT 'PROPOSED',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_quote_client ON charter_quotes(client_email);

CREATE TABLE IF NOT EXISTS saf_fuel_depots (
    id BIGSERIAL PRIMARY KEY,
    airport_id BIGINT NOT NULL REFERENCES airports(id) ON DELETE CASCADE,
    depot_name VARCHAR(100) NOT NULL,
    saf_blend_ratio_percent INT NOT NULL DEFAULT 35,
    current_volume_liters NUMERIC(12,2) NOT NULL DEFAULT 250000.00,
    capacity_liters NUMERIC(12,2) NOT NULL DEFAULT 500000.00,
    price_premium_per_liter NUMERIC(6,3) NOT NULL DEFAULT 0.450,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_saf_airport ON saf_fuel_depots(airport_id);

CREATE TABLE IF NOT EXISTS flight_emissions_corsia_records (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    fuel_burned_kg NUMERIC(10,2) NOT NULL,
    saf_fuel_used_kg NUMERIC(10,2) NOT NULL DEFAULT 0.00,
    gross_co2_metric_tons NUMERIC(8,3) NOT NULL,
    net_co2_metric_tons NUMERIC(8,3) NOT NULL,
    corsia_compliance_status VARCHAR(20) NOT NULL DEFAULT 'COMPLIANT',
    verified_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_emissions_flight ON flight_emissions_corsia_records(flight_id);

CREATE TABLE IF NOT EXISTS carbon_offset_projects (
    id BIGSERIAL PRIMARY KEY,
    project_name VARCHAR(150) NOT NULL,
    project_type VARCHAR(50) NOT NULL,
    certification_standard VARCHAR(50) NOT NULL,
    cost_per_metric_ton NUMERIC(8,2) NOT NULL DEFAULT 18.50,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

-- Seed Charter Aircraft Fleet
INSERT INTO charter_aircraft (tail_number, aircraft_model, cabin_seating_capacity, hourly_charter_rate, range_nautical_miles, home_base_airport_id)
SELECT 'N900GA', 'Gulfstream G650ER', 14, 11500.00, 7500, a.id
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO charter_aircraft (tail_number, aircraft_model, cabin_seating_capacity, hourly_charter_rate, range_nautical_miles, home_base_airport_id)
SELECT 'G-GLB7', 'Bombardier Global 7500', 16, 12800.00, 7700, a.id
FROM airports a WHERE a.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO charter_aircraft (tail_number, aircraft_model, cabin_seating_capacity, hourly_charter_rate, range_nautical_miles, home_base_airport_id)
SELECT 'N450CL', 'Cessna Citation Longitude', 10, 7800.00, 3500, a.id
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed SAF Depots
INSERT INTO saf_fuel_depots (airport_id, depot_name, saf_blend_ratio_percent, current_volume_liters, capacity_liters)
SELECT a.id, 'JFK Hydrant SAF Terminal Alpha', 35, 380000.00, 500000.00
FROM airports a WHERE a.iata_code = 'JFK' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO saf_fuel_depots (airport_id, depot_name, saf_blend_ratio_percent, current_volume_liters, capacity_liters)
SELECT a.id, 'LHR BioHub Sustainable Fuel Depository', 50, 420000.00, 600000.00
FROM airports a WHERE a.iata_code = 'LHR' LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed Carbon Offset Projects
INSERT INTO carbon_offset_projects (project_name, project_type, certification_standard, cost_per_metric_ton)
VALUES
('Amazon Basin Bio-Corridor Reforestation', 'REFORESTATION', 'VERRA_VCS', 16.50),
('Iceland Geothermal Direct Air Carbon Capture', 'DIRECT_AIR_CAPTURE', 'PURO_EARTH', 45.00),
('North Sea Blue Carbon Giant Kelp Sanctuary', 'OCEAN_KELP_RESTORATION', 'GOLD_STANDARD', 22.00)
ON CONFLICT DO NOTHING;
