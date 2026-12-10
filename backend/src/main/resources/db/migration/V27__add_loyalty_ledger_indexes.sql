CREATE INDEX IF NOT EXISTS idx_mileage_tx_account_created ON mileage_transactions(loyalty_account_id, created_at);
