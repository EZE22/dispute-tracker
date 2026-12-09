-- V2: synthetic card transactions so every environment (laptop, CI, tests)
-- starts with the same known data. All merchants and card digits are made up.
-- Never edit after merge; add a new V3 file instead.
--
-- Fixed timestamps, not now(), so the data is identical on every run.
-- Row order matters: tests rely on Harbor Cafe being id 1 on a fresh database.

INSERT INTO card_transaction (card_last_four, merchant_name, amount, currency, transacted_at)
VALUES
    ('4821', 'Harbor Cafe',             42.50, 'USD', '2026-11-02T08:15:00Z'),
    ('4821', 'Lighthouse Electronics', 899.99, 'USD', '2026-11-05T19:42:00Z'),
    ('1937', 'Metro Fuel Stop',         63.20, 'USD', '2026-11-09T07:03:00Z'),
    ('5560', 'City Books and Games',    27.85, 'USD', '2026-11-14T16:30:00Z'),
    ('5560', 'Bayside Streaming',       15.99, 'USD', '2026-11-20T00:00:00Z');
