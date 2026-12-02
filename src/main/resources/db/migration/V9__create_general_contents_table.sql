CREATE TABLE general_contents (
    id UUID PRIMARY KEY,
    resume_url VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO general_contents (id, resume_url, created_at, updated_at)
SELECT gen_random_uuid(), NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM general_contents);
