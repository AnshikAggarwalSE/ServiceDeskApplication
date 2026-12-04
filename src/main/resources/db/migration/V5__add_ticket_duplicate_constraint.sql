ALTER TABLE tickets
    ADD COLUMN title_normalized VARCHAR(120);

UPDATE tickets
SET title_normalized = LOWER(TRIM(title));

ALTER TABLE tickets
    ALTER COLUMN title_normalized SET NOT NULL;

ALTER TABLE tickets
    ADD CONSTRAINT uq_tickets_requester_title_priority
        UNIQUE (requester_id, title_normalized, priority);