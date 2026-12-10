# ADR-003: Concurrency-Safe Flight Seat Locking

## Status
Accepted

## Decision
Enforce database unique constraints on `(flight_id, seat_id)` paired with time-bounded `LOCKED` allocations and pessimistic locking during checkout confirmation.
