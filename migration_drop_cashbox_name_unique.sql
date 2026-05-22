-- Run this script once in your PostgreSQL database to allow cashbox names to be reused
-- (e.g. after closing a cashbox, the same user can open a new one with the same name)
-- Hibernate's ddl-auto=update does NOT drop existing unique constraints automatically.

ALTER TABLE cash_boxes DROP CONSTRAINT IF EXISTS cash_boxes_name_key;
ALTER TABLE cash_boxes DROP CONSTRAINT IF EXISTS uq_cashboxes_name;
ALTER TABLE cash_boxes DROP CONSTRAINT IF EXISTS uk_cashboxes_name;

-- Verify the constraint is gone:
-- SELECT conname FROM pg_constraint WHERE conrelid = 'cash_boxes'::regclass AND contype = 'u';
