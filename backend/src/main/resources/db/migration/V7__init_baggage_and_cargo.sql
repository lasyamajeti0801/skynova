-- ==============================================================================
-- V7: Baggage Handling System, RFID Tagging, Cargo Hold Weight & Balance, PIR Claims
-- ==============================================================================

-- 1. Baggage Items Table
CREATE TABLE IF NOT EXISTS baggage_items (
    id BIGSERIAL PRIMARY KEY,
    tag_number VARCHAR(10) NOT NULL UNIQUE,
    passenger_id BIGINT NOT NULL REFERENCES passengers(id) ON DELETE CASCADE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE RESTRICT,
    check_in_record_id BIGINT REFERENCES check_in_records(id) ON DELETE SET NULL,
    weight_kg NUMERIC(5, 2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'CHECKED_IN',
    cargo_compartment VARCHAR(30) NOT NULL DEFAULT 'AFT_HOLD',
    rfid_epc VARCHAR(64) UNIQUE,
    destination_carousel VARCHAR(20) DEFAULT 'CAROUSEL-3',
    last_scanned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_scanned_location VARCHAR(100) DEFAULT 'Check-in Counter Desk',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_baggage_tag ON baggage_items(tag_number);
CREATE INDEX idx_baggage_flight ON baggage_items(flight_id);
CREATE INDEX idx_baggage_passenger ON baggage_items(passenger_id);
CREATE INDEX idx_baggage_rfid ON baggage_items(rfid_epc);

-- 2. Baggage Tracking Scans Audit Table
CREATE TABLE IF NOT EXISTS baggage_tracking_scans (
    id BIGSERIAL PRIMARY KEY,
    baggage_id BIGINT NOT NULL REFERENCES baggage_items(id) ON DELETE CASCADE,
    status VARCHAR(30) NOT NULL,
    scanned_location VARCHAR(100) NOT NULL,
    scanned_by VARCHAR(100),
    scanned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    comments VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_tracking_baggage ON baggage_tracking_scans(baggage_id);
CREATE INDEX idx_tracking_scanned_at ON baggage_tracking_scans(scanned_at);

-- 3. Lost Luggage Claims (Property Irregularity Reports - PIR) Table
CREATE TABLE IF NOT EXISTS lost_luggage_claims (
    id BIGSERIAL PRIMARY KEY,
    pir_reference VARCHAR(20) NOT NULL UNIQUE,
    baggage_id BIGINT REFERENCES baggage_items(id) ON DELETE SET NULL,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    passenger_id BIGINT NOT NULL REFERENCES passengers(id) ON DELETE CASCADE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE RESTRICT,
    claim_status VARCHAR(30) NOT NULL DEFAULT 'FILED',
    bag_description TEXT NOT NULL,
    delivery_address TEXT,
    contact_phone VARCHAR(30),
    compensation_amount NUMERIC(10, 2) DEFAULT 0.00,
    filed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_pir_reference ON lost_luggage_claims(pir_reference);
CREATE INDEX idx_pir_booking ON lost_luggage_claims(booking_id);
CREATE INDEX idx_pir_status ON lost_luggage_claims(claim_status);

-- ==============================================================================
-- Seed Data
-- ==============================================================================

-- Seed Baggage Item for Alex Taylor on SF101
INSERT INTO baggage_items (
    tag_number, passenger_id, flight_id, check_in_record_id, weight_kg,
    status, cargo_compartment, rfid_epc, destination_carousel,
    last_scanned_at, last_scanned_location
)
SELECT '0001019283', p.id, f.id, cir.id, 22.50,
       'LOADED', 'FORWARD_HOLD', 'E28011602000002100000001', 'CAROUSEL-4',
       CURRENT_TIMESTAMP, 'Ramp Apron Hold Loader Gate B22'
FROM passengers p
JOIN bookings b ON b.id = p.booking_id
JOIN flights f ON f.flight_number = 'SF101'
LEFT JOIN check_in_records cir ON cir.passenger_id = p.id AND cir.flight_id = f.id
WHERE b.pnr = 'KL82M9'
ON CONFLICT (tag_number) DO NOTHING;

-- Seed Tracking Scans for Alex Taylor's bag
INSERT INTO baggage_tracking_scans (baggage_id, status, scanned_location, scanned_by, comments)
SELECT bi.id, 'CHECKED_IN', 'Terminal 4 Check-In Desk 08', 'agent_smith', 'Bag accepted within 23kg allowance'
FROM baggage_items bi WHERE bi.tag_number = '0001019283'
ON CONFLICT DO NOTHING;

INSERT INTO baggage_tracking_scans (baggage_id, status, scanned_location, scanned_by, comments)
SELECT bi.id, 'SECURITY_SCREENED', 'EDS X-Ray Security Matrix Belt 2', 'tsa_inspector', 'Clear of explosives and hazardous items'
FROM baggage_items bi WHERE bi.tag_number = '0001019283'
ON CONFLICT DO NOTHING;

INSERT INTO baggage_tracking_scans (baggage_id, status, scanned_location, scanned_by, comments)
SELECT bi.id, 'SORTED', 'Automated Sorter Pier 14 (Gate B22)', 'sorter_plc_01', 'Routed to flight cart SF101-C1'
FROM baggage_items bi WHERE bi.tag_number = '0001019283'
ON CONFLICT DO NOTHING;

INSERT INTO baggage_tracking_scans (baggage_id, status, scanned_location, scanned_by, comments)
SELECT bi.id, 'LOADED', 'Aircraft Forward Cargo Hold Door 1', 'ramp_loader_04', 'Stowed in Container ULD-04'
FROM baggage_items bi WHERE bi.tag_number = '0001019283'
ON CONFLICT DO NOTHING;
