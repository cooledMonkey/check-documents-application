ALTER TABLE notifications DROP COLUMN IF EXISTS is_read;
ALTER TABLE notifications RENAME COLUMN iss_read TO is_read;