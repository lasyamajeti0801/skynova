# Booking State Machine

## States
`INITIATED` -> `CONFIRMED` -> `CANCELLED` -> `REFUNDED`

## Invariants
- Seat locks expire automatically if checkout is not completed within the lock TTL.
- Cancelled confirmed bookings trigger refund quote evaluation.
