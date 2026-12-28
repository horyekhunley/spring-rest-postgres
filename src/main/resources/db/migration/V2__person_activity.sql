CREATE TABLE person_activity (
    id BIGSERIAL PRIMARY KEY,
    operation VARCHAR(10) NOT NULL CHECK (operation IN ('CREATED', 'UPDATED', 'DELETED')),
    occurred_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX person_activity_occurred_at_idx ON person_activity (occurred_at);
