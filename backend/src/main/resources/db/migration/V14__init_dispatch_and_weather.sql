-- ==============================================================================
-- V14: Operational Flight Plan (OFP), Critical Fuel, ETOPS, Weather & NOTAMs
-- ==============================================================================

CREATE TABLE IF NOT EXISTS operational_flight_plans (
    id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL UNIQUE REFERENCES flights(id) ON DELETE CASCADE,
    ofp_number VARCHAR(30) NOT NULL UNIQUE,
    planned_flight_level VARCHAR(10) NOT NULL DEFAULT 'FL370',
    cost_index INT NOT NULL DEFAULT 45,
    trip_fuel_kg NUMERIC(10,2) NOT NULL,
    contingency_fuel_kg NUMERIC(10,2) NOT NULL,
    alternate_fuel_kg NUMERIC(10,2) NOT NULL,
    final_reserve_fuel_kg NUMERIC(10,2) NOT NULL,
    extra_holding_fuel_kg NUMERIC(10,2) DEFAULT 0.0,
    block_fuel_kg NUMERIC(10,2) NOT NULL,
    alternate_airport_iata VARCHAR(5) NOT NULL DEFAULT 'BOS',
    etops_rule_minutes INT DEFAULT 180,
    dispatcher_name VARCHAR(50) NOT NULL,
    dispatch_status VARCHAR(20) NOT NULL DEFAULT 'FILED',
    captain_signature VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_ofp_flight ON operational_flight_plans(flight_id);
CREATE INDEX idx_ofp_status ON operational_flight_plans(dispatch_status);

CREATE TABLE IF NOT EXISTS flight_waypoints (
    id BIGSERIAL PRIMARY KEY,
    ofp_id BIGINT NOT NULL REFERENCES operational_flight_plans(id) ON DELETE CASCADE,
    sequence_order INT NOT NULL,
    waypoint_ident VARCHAR(10) NOT NULL,
    airway VARCHAR(10),
    latitude NUMERIC(10,6) NOT NULL,
    longitude NUMERIC(10,6) NOT NULL,
    flight_level VARCHAR(10) NOT NULL,
    wind_component_kts INT DEFAULT 0,
    temperature_celsius INT DEFAULT -48,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_wp_ofp ON flight_waypoints(ofp_id);

CREATE TABLE IF NOT EXISTS aviation_weather_reports (
    id BIGSERIAL PRIMARY KEY,
    airport_iata VARCHAR(5) NOT NULL,
    report_type VARCHAR(10) NOT NULL,
    raw_text TEXT NOT NULL,
    flight_category VARCHAR(10) NOT NULL,
    wind_direction_degrees INT,
    wind_speed_knots INT,
    wind_gust_knots INT,
    visibility_statute_miles NUMERIC(4,1),
    altimeter_hpa NUMERIC(6,2),
    temperature_c INT,
    dewpoint_c INT,
    observation_time TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_wx_airport ON aviation_weather_reports(airport_iata);
CREATE INDEX idx_wx_type ON aviation_weather_reports(report_type);

CREATE TABLE IF NOT EXISTS notam_advisories (
    id BIGSERIAL PRIMARY KEY,
    notam_key VARCHAR(20) NOT NULL UNIQUE,
    airport_iata VARCHAR(5) NOT NULL,
    q_code VARCHAR(10),
    subject VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    effective_from TIMESTAMP WITH TIME ZONE NOT NULL,
    effective_to TIMESTAMP WITH TIME ZONE NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_notam_airport ON notam_advisories(airport_iata);

-- Seed Sample Weather & NOTAMs
INSERT INTO aviation_weather_reports (airport_iata, report_type, raw_text, flight_category, wind_direction_degrees, wind_speed_knots, wind_gust_knots, visibility_statute_miles, altimeter_hpa, temperature_c, dewpoint_c, observation_time)
VALUES
('JFK', 'METAR', 'KJFK 031251Z 24014G22KT 10SM BKN045 22/14 A2992 RMK AO2 SLP131', 'VFR', 240, 14, 22, 10.0, 1013.2, 22, 14, CURRENT_TIMESTAMP),
('LHR', 'METAR', 'EGLL 031250Z 09008KT 9999 FEW030 18/10 Q1018 NOSIG', 'VFR', 90, 8, NULL, 10.0, 1018.0, 18, 10, CURRENT_TIMESTAMP),
('CDG', 'METAR', 'LFPG 031230Z 35012KT 9999 SCT025 17/09 Q1016 NOSIG', 'VFR', 350, 12, NULL, 10.0, 1016.0, 17, 9, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

INSERT INTO notam_advisories (notam_key, airport_iata, q_code, subject, description, effective_from, effective_to, severity)
VALUES
('A0114/26', 'JFK', 'QMRLC', 'RWY 04L/22R Closed for Resurfacing', 'RWY 04L/22R CLSD DUE TO PAVEMENT REHABILITATION. TAXIWAYS J AND K RESTRICTED.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP + INTERVAL '14 days', 'HIGH'),
('A0289/26', 'LHR', 'QICAS', 'ILS RWY 27L Glideslope Unserviceable', 'ILS RWY 27L GLIDEPATH U/S. LOC ONLY APPROACHES AUTHORIZED MINIMA 350 FT.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP + INTERVAL '3 days', 'MEDIUM')
ON CONFLICT DO NOTHING;
