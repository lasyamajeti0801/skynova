CREATE INDEX IF NOT EXISTS idx_payments_booking_status ON payments(booking_id, payment_status);
