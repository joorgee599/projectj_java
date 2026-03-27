-- V5: Add new nullable columns to inventory tables
-- Existing columns (status TINYINT, type TINYINT) are NOT modified.
-- Java entities use @Enumerated(EnumType.ORDINAL) to map to TINYINT.
-- All new columns are nullable so existing data and other projects are unaffected.

ALTER TABLE inventories ADD COLUMN IF NOT EXISTS reference_type VARCHAR(50)    NULL;
ALTER TABLE inventories ADD COLUMN IF NOT EXISTS reference_id   BIGINT          NULL;

ALTER TABLE inventories_details ADD COLUMN IF NOT EXISTS unit_cost DECIMAL(10, 2) NULL;

