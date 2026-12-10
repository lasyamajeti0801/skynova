-- ==============================================================================
-- V8: Flight Crew Rostering, FAA/EASA FTL Compliance & Aircraft Maintenance
-- ==============================================================================

-- 1. Crew Members Table
CREATE TABLE IF NOT EXISTS crew_members (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    employee_id VARCHAR(30) NOT NULL UNIQUE,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(30),
    role VARCHAR(30) NOT NULL,
    aircraft_type_rating VARCHAR(60) NOT NULL,
    license_number VARCHAR(50) NOT NULL UNIQUE,
    license_expiry DATE NOT NULL,
    medical_expiry DATE NOT NULL,
    total_flight_hours NUMERIC(7, 2) NOT NULL DEFAULT 0.00,
    last_duty_end TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_crew_employee ON crew_members(employee_id);
CREATE INDEX idx_crew_role ON crew_members(role);
CREATE INDEX idx_crew_type_rating ON crew_members(aircraft_type_rating);

-- 2. Crew Roster Assignments Table
CREATE TABLE IF NOT EXISTS crew_roster_assignments (
    id BIGSERIAL PRIMARY KEY,
    crew_member_id BIGINT NOT NULL REFERENCES crew_members(id) ON DELETE CASCADE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    role_on_flight VARCHAR(30) NOT NULL,
    report_time TIMESTAMP WITH TIME ZONE NOT NULL,
    release_time TIMESTAMP WITH TIME ZONE NOT NULL,
    duty_duration_minutes INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_crew_flight_roster UNIQUE (crew_member_id, flight_id)
);

CREATE INDEX idx_roster_flight ON crew_roster_assignments(flight_id);
CREATE INDEX idx_roster_crew ON crew_roster_assignments(crew_member_id);
CREATE INDEX idx_roster_report ON crew_roster_assignments(report_time);

-- 3. Aircraft Maintenance & Technical Pilot Logbook (TLB) Table
CREATE TABLE IF NOT EXISTS aircraft_maintenance_logs (
    id BIGSERIAL PRIMARY KEY,
    aircraft_id BIGINT NOT NULL REFERENCES aircraft(id) ON DELETE CASCADE,
    log_number VARCHAR(30) NOT NULL UNIQUE,
    log_type VARCHAR(40) NOT NULL,
    title VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    mel_category VARCHAR(30) NOT NULL DEFAULT 'NONE',
    is_grounding BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    reported_by_pilot VARCHAR(100),
    certified_by_engineer VARCHAR(100),
    action_taken TEXT,
    reported_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_maint_aircraft ON aircraft_maintenance_logs(aircraft_id);
CREATE INDEX idx_maint_log_number ON aircraft_maintenance_logs(log_number);
CREATE INDEX idx_maint_status ON aircraft_maintenance_logs(status);
CREATE INDEX idx_maint_grounding ON aircraft_maintenance_logs(is_grounding);

-- ==============================================================================
-- Seed Realistic Data
-- ==============================================================================

-- Seed Crew Members
INSERT INTO crew_members (
    employee_id, first_name, last_name, email, phone, role,
    aircraft_type_rating, license_number, license_expiry, medical_expiry,
    total_flight_hours, last_duty_end, is_active
) VALUES
('CRW-1001', 'Marcus', 'Vance', 'captain.vance@aero.com', '+1 (555) 301-4411', 'CAPTAIN',
 'Boeing 787 Dreamliner', 'ATPL-992810', '2028-12-31', '2027-06-30', 8450.50, CURRENT_TIMESTAMP - INTERVAL '24 HOURS', TRUE),
('CRW-1002', 'Elena', 'Rostova', 'fo.rostova@aero.com', '+1 (555) 301-4412', 'FIRST_OFFICER',
 'Boeing 787 Dreamliner', 'CPL-881920', '2027-10-31', '2027-08-31', 3120.00, CURRENT_TIMESTAMP - INTERVAL '24 HOURS', TRUE),
('CRW-2001', 'Chloe', 'Dupont', 'purser.dupont@aero.com', '+1 (555) 301-4413', 'FLIGHT_PURSER',
 'Boeing 787 Dreamliner', 'CCA-771829', '2028-05-15', '2027-12-31', 4200.00, CURRENT_TIMESTAMP - INTERVAL '24 HOURS', TRUE),
('CRW-2002', 'Liam', 'OConnor', 'fa.oconnor@aero.com', '+1 (555) 301-4414', 'FLIGHT_ATTENDANT',
 'Boeing 787 Dreamliner', 'CCA-661720', '2028-05-15', '2027-12-31', 1850.00, CURRENT_TIMESTAMP - INTERVAL '24 HOURS', TRUE)
ON CONFLICT (employee_id) DO NOTHING;

-- Seed Roster Assignment for flight SF101
INSERT INTO crew_roster_assignments (
    crew_member_id, flight_id, role_on_flight, report_time, release_time, duty_duration_minutes, status
)
SELECT cm.id, f.id, cm.role,
       f.scheduled_departure_time - INTERVAL '90 MINUTES',
       f.scheduled_arrival_time + INTERVAL '45 MINUTES',
       ROUND(EXTRACT(EPOCH FROM ((f.scheduled_arrival_time + INTERVAL '45 MINUTES') - (f.scheduled_departure_time - INTERVAL '90 MINUTES'))) / 60),
       'SCHEDULED'
FROM crew_members cm
JOIN flights f ON f.flight_number = 'SF101'
WHERE cm.employee_id IN ('CRW-1001', 'CRW-1002', 'CRW-2001', 'CRW-2002')
ON CONFLICT (crew_member_id, flight_id) DO NOTHING;

-- Seed Maintenance Logs for Aircraft N-AERO-01
INSERT INTO aircraft_maintenance_logs (
    aircraft_id, log_number, log_type, title, description,
    mel_category, is_grounding, status, reported_by_pilot, certified_by_engineer, action_taken, reported_at
)
SELECT a.id, 'TLB-2026-00041', 'PILOT_SNAG_REPORT', 'Galley 2 Convection Oven Circuit Breaker Trip',
       'Aft galley secondary oven breaker tripped during pre-flight meal service testing. Primary oven operational.',
       'CAT_C_10_DAYS', FALSE, 'DEFERRED', 'Capt. Marcus Vance', 'Eng. Robert Paulson',
       'Inspected wiring and element resistance. Oven deactivated and placarded INOP per MEL 25-30-01 Item 2. Aircraft released for passenger service.',
       CURRENT_TIMESTAMP - INTERVAL '3 HOURS'
FROM aircraft a WHERE a.registration_number = 'N-AERO-01'
ON CONFLICT (log_number) DO NOTHING;
