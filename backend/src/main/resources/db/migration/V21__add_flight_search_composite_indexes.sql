CREATE INDEX IF NOT EXISTS idx_flights_route_dep_status ON flights(route_id, scheduled_departure_time, status);
