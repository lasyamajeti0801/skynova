# ADR-004: Flyway Forward-Only Schema Versioning

## Status
Accepted

## Decision
All DDL changes across PostgreSQL and H2 environments are authored as immutable versioned Flyway migrations (`V1__...` onward) in `backend/src/main/resources/db/migration`.
