ALTER TABLE users
    ADD COLUMN IF NOT EXISTS token_version INTEGER NOT NULL DEFAULT 0;

ALTER TABLE flight_bookings
    ADD COLUMN IF NOT EXISTS passenger_names VARCHAR(500);

ALTER TABLE flight_bookings
    ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(100);

CREATE UNIQUE INDEX IF NOT EXISTS uk_flight_bookings_idempotency_key
    ON flight_bookings(idempotency_key)
    WHERE idempotency_key IS NOT NULL;
