CREATE INDEX IF NOT EXISTS idx_baggage_flight_status ON baggage_items(flight_id, status);
