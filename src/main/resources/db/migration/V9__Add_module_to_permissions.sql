ALTER TABLE auth_permissions ADD COLUMN IF NOT EXISTS module VARCHAR(50) NULL AFTER description;
