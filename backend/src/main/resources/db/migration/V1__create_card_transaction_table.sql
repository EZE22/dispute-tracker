-- V1: card transactions that support agents can open disputes against.
-- Data is synthetic (seeded in plan step 6). Never edit this file after it
-- is merged: Flyway checksums it, so changes go in a new V2, V3, ... file.

CREATE TABLE card_transaction (
    -- Database generated id. IDENTITY is the SQL standard way; avoid SERIAL.
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Only the last 4 digits. Never store a full card number (PCI rules).
    card_last_four   CHAR(4)        NOT NULL CHECK (card_last_four ~ '^[0-9]{4}$'),
    merchant_name    VARCHAR(200)   NOT NULL,
    -- NUMERIC is exact. Never use FLOAT for money: 0.1 + 0.2 is not 0.3.
    amount           NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    -- ISO 4217 code such as USD.
    currency         CHAR(3)        NOT NULL,
    -- TIMESTAMPTZ stores an exact moment, so time zones cannot shift it.
    transacted_at    TIMESTAMPTZ    NOT NULL,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now()
);
