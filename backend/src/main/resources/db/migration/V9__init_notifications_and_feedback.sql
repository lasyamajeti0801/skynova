-- ==============================================================================
-- V9: Real-time Notifications, Flight Alerts & Customer Feedback (NPS)
-- ==============================================================================

-- 1. Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    booking_id BIGINT REFERENCES bookings(id) ON DELETE SET NULL,
    flight_id BIGINT REFERENCES flights(id) ON DELETE SET NULL,
    type VARCHAR(40) NOT NULL,
    channel VARCHAR(20) NOT NULL DEFAULT 'IN_APP',
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP WITH TIME ZONE,
    sent_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_notif_user ON notifications(user_id);
CREATE INDEX idx_notif_flight ON notifications(flight_id);
CREATE INDEX idx_notif_unread ON notifications(user_id, is_read);
CREATE INDEX idx_notif_sent ON notifications(sent_at);

-- 2. Customer Reviews & Net Promoter Score (NPS) Table
CREATE TABLE IF NOT EXISTS customer_reviews (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    flight_id BIGINT NOT NULL REFERENCES flights(id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    passenger_name VARCHAR(100) NOT NULL,
    overall_rating INT NOT NULL CHECK (overall_rating BETWEEN 1 AND 5),
    cleanliness_rating INT NOT NULL CHECK (cleanliness_rating BETWEEN 1 AND 5),
    crew_service_rating INT NOT NULL CHECK (crew_service_rating BETWEEN 1 AND 5),
    punctuality_rating INT NOT NULL CHECK (punctuality_rating BETWEEN 1 AND 5),
    catering_rating INT NOT NULL CHECK (catering_rating BETWEEN 1 AND 5),
    nps_score INT NOT NULL CHECK (nps_score BETWEEN 0 AND 10),
    review_title VARCHAR(150),
    comment TEXT,
    verified_flight BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_booking_flight_review UNIQUE (booking_id, flight_id)
);

CREATE INDEX idx_review_flight ON customer_reviews(flight_id);
CREATE INDEX idx_review_booking ON customer_reviews(booking_id);
CREATE INDEX idx_review_rating ON customer_reviews(overall_rating);
CREATE INDEX idx_review_nps ON customer_reviews(nps_score);

-- ==============================================================================
-- Seed Realistic Data
-- ==============================================================================

-- Seed Notification for default traveler
INSERT INTO notifications (
    user_id, booking_id, flight_id, type, channel, priority,
    title, message, is_read, sent_at
)
SELECT u.id, b.id, f.id, 'GATE_CHANGE', 'IN_APP', 'URGENT',
       'Gate Change Announcement: Flight SF101',
       'Departure gate for flight SF101 has been moved to Concourse B, Gate B22. Boarding commences at 07:20.',
       FALSE, CURRENT_TIMESTAMP - INTERVAL '30 MINUTES'
FROM users u
JOIN bookings b ON b.user_id = u.id
JOIN flights f ON f.flight_number = 'SF101'
WHERE u.username = 'traveler'
LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO notifications (
    user_id, booking_id, flight_id, type, channel, priority,
    title, message, is_read, sent_at
)
SELECT u.id, b.id, f.id, 'BOARDING_CALL', 'IN_APP', 'HIGH',
       'Now Boarding Group 1 & 2: Flight SF101',
       'SkyHigh Airways flight SF101 to London Heathrow is now boarding priority groups 1 and 2 at Gate B22.',
       FALSE, CURRENT_TIMESTAMP - INTERVAL '10 MINUTES'
FROM users u
JOIN bookings b ON b.user_id = u.id
JOIN flights f ON f.flight_number = 'SF101'
WHERE u.username = 'traveler'
LIMIT 1
ON CONFLICT DO NOTHING;

-- Seed Customer Review
INSERT INTO customer_reviews (
    booking_id, flight_id, user_id, passenger_name,
    overall_rating, cleanliness_rating, crew_service_rating,
    punctuality_rating, catering_rating, nps_score,
    review_title, comment, verified_flight
)
SELECT b.id, f.id, u.id, 'Alex Taylor',
       5, 5, 5, 4, 5, 10,
       'Flawless transatlantic Dreamliner experience',
       'Outstanding service from the cabin crew. The modern Boeing 787 cabin was quiet and spacious. In-flight dining exceeded expectations.',
       TRUE
FROM bookings b
JOIN flights f ON f.flight_number = 'SF101'
JOIN users u ON u.id = b.user_id
WHERE b.pnr = 'KL82M9'
ON CONFLICT (booking_id, flight_id) DO NOTHING;
