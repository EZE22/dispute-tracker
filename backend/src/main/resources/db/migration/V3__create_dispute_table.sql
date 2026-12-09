-- V3: disputes that support agents open against a card transaction.
-- Never edit after merge; add a new file instead.

CREATE TABLE dispute (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Foreign key: the database refuses a dispute for a transaction that does not exist.
    transaction_id  BIGINT         NOT NULL REFERENCES card_transaction (id),
    -- The customer's words. Not blank, and capped so one request cannot store megabytes.
    reason          VARCHAR(1000)  NOT NULL CHECK (length(trim(reason)) > 0),
    -- Stored as text, such as OPEN, so the data stays readable. The CHECK lists
    -- every allowed status from intent.md, so a typo can never be saved.
    status          VARCHAR(20)    NOT NULL DEFAULT 'OPEN'
                    CHECK (status IN ('OPEN', 'UNDER_REVIEW', 'RESOLVED', 'REJECTED')),
    opened_at       TIMESTAMPTZ    NOT NULL
);

-- Finding all disputes for one transaction is a common lookup; the index keeps it fast.
CREATE INDEX idx_dispute_transaction_id ON dispute (transaction_id);
