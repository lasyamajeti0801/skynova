# Production Incident Response Runbook

1. Check `/actuator/health` and recent `AuditController` logs.
2. Isolate failing domain endpoints and inspect PostgreSQL connection pool metrics.
3. Capture root cause and post-mortem action items.
