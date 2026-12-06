UPDATE readers
SET phone = 'не указан'
WHERE phone IS NULL;

ALTER TABLE readers
    ALTER COLUMN phone SET NOT NULL;