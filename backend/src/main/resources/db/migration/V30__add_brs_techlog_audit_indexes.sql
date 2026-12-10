CREATE INDEX IF NOT EXISTS idx_audit_entity_created ON audit_logs(entity_name, created_at);
