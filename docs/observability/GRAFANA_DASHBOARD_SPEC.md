# Grafana Observability Specification

- **JVM Heap & GC Pause**: `jvm_memory_used_bytes`, `jvm_gc_pause_seconds_max`
- **HikariCP Pool**: `hikaricp_connections_active`, `hikaricp_connections_pending`
- **Reservation Throughput**: `http_server_requests_seconds_count{uri=~"/api/bookings.*"}`
