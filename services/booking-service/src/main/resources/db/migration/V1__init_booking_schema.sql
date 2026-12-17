CREATE TABLE IF NOT EXISTS flight_bookings (
    booking_id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL,
    flight_name VARCHAR(100) NOT NULL,
    carrier_name VARCHAR(100) NOT NULL,
    origin VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    user_id BIGINT NOT NULL,
    no_of_seats INTEGER NOT NULL,
    seat_category VARCHAR(20) NOT NULL,
    date_of_travel DATE NOT NULL,
    arrival_time TIME NOT NULL,
    departure_time TIME NOT NULL,
    booking_status VARCHAR(25) NOT NULL,
    booking_amount DOUBLE PRECISION NOT NULL,
    refund_amount DOUBLE PRECISION,
    passenger_names VARCHAR(500),
    idempotency_key VARCHAR(100) UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_bookings_user_status_date ON flight_bookings(user_id, booking_status, date_of_travel);
