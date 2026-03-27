-- V6: Normalize inventories_details.type values to uppercase
-- The column was converted from TINYINT to VARCHAR by V5.
-- Laravel stored lowercase strings (entrada/salida/ajuste).
-- Java @Enumerated(STRING) requires exact case match with enum names (ENTRADA/SALIDA/AJUSTE).

UPDATE inventories_details
SET type = UPPER(type)
WHERE type != UPPER(type);
