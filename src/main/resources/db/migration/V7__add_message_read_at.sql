ALTER TABLE messages
    ADD COLUMN read_at TIMESTAMP(6) NULL;

UPDATE messages
SET read_at = created_at;
