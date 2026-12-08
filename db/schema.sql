-- Wiremit transfers service: database schema (PostgreSQL 16).
-- Fields come from the brief. The database enforces the business rules itself,
-- so bad data is rejected even if the API has a bug (defence in depth).

CREATE TABLE customers (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE recipients (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT       NOT NULL REFERENCES customers (id),  -- each recipient belongs to one customer
    name        VARCHAR(100) NOT NULL,
    -- Not a field: makes (id, customer_id) referenceable so transfers can prove ownership.
    CONSTRAINT uq_recipient_owner UNIQUE (id, customer_id)
);

CREATE TABLE transfers (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id  BIGINT        NOT NULL REFERENCES customers (id),
    recipient_id BIGINT        NOT NULL,
    amount       NUMERIC(12,2) NOT NULL,   -- exact decimals; floats cannot hold cents safely
    fee          NUMERIC(12,2) NOT NULL,
    total        NUMERIC(12,2) NOT NULL,
    status       VARCHAR(10)   NOT NULL DEFAULT 'PENDING',
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),   -- stored in UTC, no timezone bugs

    CONSTRAINT chk_amount_range   CHECK (amount BETWEEN 10 AND 1000),                      -- business limits
    CONSTRAINT chk_fee_minimum    CHECK (fee >= 2.00),                                     -- minimum fee
    CONSTRAINT chk_total_matches  CHECK (total = amount + fee),                            -- arithmetic cannot drift
    CONSTRAINT chk_status_allowed CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'CANCELLED')),

    -- A transfer's recipient must belong to the SAME customer.
    CONSTRAINT fk_recipient_owner FOREIGN KEY (recipient_id, customer_id)
        REFERENCES recipients (id, customer_id)
);

-- Serves "a customer's transfers, newest first".
CREATE INDEX idx_transfers_customer_created ON transfers (customer_id, created_at DESC);
-- Serves query (a): only PENDING rows are indexed, so it stays small.
CREATE INDEX idx_transfers_pending_created ON transfers (created_at) WHERE status = 'PENDING';