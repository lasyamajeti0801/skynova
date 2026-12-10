# Flyway Database Migration Guide

- Never edit an already-applied `V*__*.sql` migration file.
- Validate new migrations against both H2 (`test` profile) and PostgreSQL (`prod` profile).
