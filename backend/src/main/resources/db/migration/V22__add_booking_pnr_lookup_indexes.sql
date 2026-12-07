CREATE INDEX IF NOT EXISTS idx_bookings_user_status_created ON bookings(user_id, booking_status, created_at);
