# ADR-002: Stateless JWT Access + Rotating Refresh Tokens

## Status
Accepted

## Decision
Issue short-lived 15-minute HMAC-SHA256 JWT access tokens paired with 7-day persisted refresh tokens rotated on every `/api/auth/refresh` call.
