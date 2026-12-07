CREATE INDEX IF NOT EXISTS idx_ofp_flight_status ON operational_flight_plans(flight_id, dispatch_status);
