-- Sample data. All names are fake. Assumes a fresh database, so ids start at 1.
-- Dates are relative to now() so queries (a) and (b) always have rows to show.

INSERT INTO customers (name) VALUES
    ('Tendai Moyo'),        -- id 1
    ('Rutendo Chikwanha'),  -- id 2
    ('Farai Ndlovu'),       -- id 3
    ('Chipo Dube');         -- id 4 (never sends a transfer: query (c))

INSERT INTO recipients (customer_id, name) VALUES
    (1, 'Grace Moyo'),          -- id 1
    (1, 'Tawanda Moyo'),        -- id 2
    (2, 'Blessing Chikwanha'),  -- id 3
    (3, 'Nyasha Ndlovu'),       -- id 4
    (3, 'Kudzai Sibanda');      -- id 5

-- fee = max(3% of amount, 2.00); total = amount + fee
INSERT INTO transfers (customer_id, recipient_id, amount, fee, total, status, created_at) VALUES
    (1, 1,  100.00,  3.00,  103.00, 'PAID',      now() - interval '2 days'),
    (1, 1,  250.00,  7.50,  257.50, 'PENDING',   now() - interval '3 hours'),    -- older than 1 hour
    (1, 2,   50.00,  2.00,   52.00, 'CANCELLED', now() - interval '1 day'),
    (1, 2,  500.00, 15.00,  515.00, 'PAID',      now() - interval '40 days'),    -- last month
    (2, 3,   20.00,  2.00,   22.00, 'PENDING',   now() - interval '10 minutes'), -- too recent for query (a)
    (2, 3, 1000.00, 30.00, 1030.00, 'PAID',      now() - interval '5 days'),     -- upper limit
    (2, 3,   75.00,  2.25,   77.25, 'FAILED',    now() - interval '6 hours'),
    (3, 4,  200.00,  6.00,  206.00, 'PENDING',   now() - interval '26 hours'),   -- older than 1 hour
    (3, 5,  150.00,  4.50,  154.50, 'PAID',      now() - interval '3 days'),
    (3, 5,   10.00,  2.00,   12.00, 'PAID',      now() - interval '60 days'),    -- lower limit
    (3, 4,  300.00,  9.00,  309.00, 'FAILED',    now() - interval '12 hours'),
    (1, 1,   66.67,  2.00,   68.67, 'PAID',      now() - interval '20 minutes'); -- 3% is 2.0001, so the 2.00 minimum applies