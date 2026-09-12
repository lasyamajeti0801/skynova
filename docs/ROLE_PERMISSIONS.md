# Role-Based Access Control (RBAC) & Security Specification

This document details the security architecture, authorization mechanisms, and role-permission matrices implemented in the Airline Reservation & Airport Management System (ARAMS).

---

## 1. System Roles

The system strictly partitions duties among 10 distinct operational, administrative, and traveler roles:

1. **`ROLE_SUPER_ADMIN`**: Complete global oversight. Authorizes administrative employees, manages role assignments, accesses system-wide audit logs, and configures environment variables.
2. **`ROLE_AIRPORT_ADMIN`**: Manages physical airport infrastructure: terminals, concourses, gates, runways, check-in desks, and security checkpoints.
3. **`ROLE_AIRLINE_ADMIN`**: Manages airline corporate profiles, fleet aircraft, seat configurations, fare classes, and baggage policies.
4. **`ROLE_FLIGHT_OPS_MANAGER`**: Oversees real-time flight schedules, aircraft dispatching, runway and gate assignment slots, flight delay announcements, and weather cancellations.
5. **`ROLE_GROUND_STAFF`**: Handles turnarounds on the ramp, luggage loading, refueling coordination, and gate status confirmations.
6. **`ROLE_CHECKIN_STAFF`**: Operates airport terminal check-in desks, verifies traveler passports, checks in luggage, issues baggage tags, and reassigns seating.
7. **`ROLE_SECURITY_STAFF`**: Manages airport security screening checkpoints, passenger biometric verification, and gate boarding barcode scanning.
8. **`ROLE_FINANCE_STAFF`**: Reviews revenue streams, processes cancellation refund requests, manages invoices, and oversees promotional coupons.
9. **`ROLE_CUSTOMER`**: End-user traveler. Searches flight routes, reserves seats, purchases tickets, checks in online, downloads boarding passes, and submits support inquiries.
10. **`ROLE_CUSTOMER_SUPPORT`**: Responds to customer support tickets, handles flight change requests, and manages customer feedback reviews.

---

## 2. Granular Permissions

| Permission Identifier | Category | Description |
|---|---|---|
| `USER_MANAGE` | IAM | Create, update, activate, and deactivate employee accounts |
| `ROLE_ASSIGN` | IAM | Modify role assignments for system identities |
| `AUDIT_LOG_VIEW` | IAM | Query immutable audit records across all services |
| `AIRPORT_WRITE` | Airport | Create or update airports, terminals, and runways |
| `GATE_ALLOCATE` | Airport | Assign or reassign flight gates; resolve gate overlaps |
| `RUNWAY_ALLOCATE` | Airport | Allocate departure and arrival runway slots |
| `AIRLINE_WRITE` | Fleet | Create airlines and register physical aircraft |
| `AIRCRAFT_CONFIG` | Fleet | Configure cabin layouts (Economy, Business, First) |
| `FLIGHT_CREATE` | Operations | Create and publish scheduled flight routes |
| `FLIGHT_DISPATCH` | Operations | Transition flight status (Boarding, Departed, Landed) |
| `CREW_ASSIGN` | Operations | Assign pilots and cabin crew to flight rosters |
| `MAINTENANCE_LOG` | Maintenance | Ground aircraft, record A/B/C/D maintenance checks |
| `CHECKIN_DESK` | Ground | Process passenger counter check-ins |
| `BOARDING_SCAN` | Security | Scan 2D barcode at boarding gates |
| `BAGGAGE_TAG` | Logistics | Generate baggage tags and track transit milestones |
| `REFUND_EXECUTE` | Finance | Authorize and execute financial refund payouts |
| `SUPPORT_REPLY` | Support | Respond to traveler tickets and update issue status |

---

## 3. JWT & Security Token Lifecycle

1. **Authentication:** Clients submit credentials via `POST /api/auth/login`.
2. **Access Token:** A stateless HMAC-SHA256 JWT is issued with a 15-minute expiration (`app.jwt.access-token-expiration-ms`). Claims include `userId`, `email`, and authorities (`ROLE_*` and granular permissions).
3. **Refresh Token:** A cryptographically random UUID token is issued with a 7-day expiration (`app.jwt.refresh-token-expiration-ms`) and stored in PostgreSQL (`refresh_tokens` table).
4. **Token Refresh:** When access tokens expire, clients call `POST /api/auth/refresh`. The refresh token is validated, rotated to prevent replay attacks, and a new token pair is issued.
5. **Brute Force Protection:** 5 consecutive failed authentication attempts automatically lock the account for 15 minutes.
6. **Session Invalidation:** Logging out (`POST /api/auth/logout`) or changing passwords deletes all active refresh tokens for the principal.
