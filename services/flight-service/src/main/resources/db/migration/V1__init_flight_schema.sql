CREATE TABLE IF NOT EXISTS carriers (
    carrier_id BIGSERIAL PRIMARY KEY,
    carrier_name VARCHAR(100) NOT NULL UNIQUE,
    discount_thirty_days DOUBLE PRECISION NOT NULL,
    discount_sixty_days DOUBLE PRECISION NOT NULL,
    discount_ninety_days DOUBLE PRECISION NOT NULL,
    bulk_booking_discount DOUBLE PRECISION NOT NULL,
    refund_two_days_before DOUBLE PRECISION NOT NULL,
    refund_ten_days_before DOUBLE PRECISION NOT NULL,
    refund_twenty_days_or_more_before DOUBLE PRECISION NOT NULL,
    silver_user_discount DOUBLE PRECISION NOT NULL,
    gold_user_discount DOUBLE PRECISION NOT NULL,
    platinum_user_discount DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS flights (
    flight_id BIGSERIAL PRIMARY KEY,
    flight_name VARCHAR(100) NOT NULL,
    carrier_id BIGINT NOT NULL REFERENCES carriers(carrier_id),
    origin VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    air_fare DOUBLE PRECISION NOT NULL,
    seat_capacity_economy INTEGER NOT NULL,
    seat_capacity_business INTEGER NOT NULL,
    seat_capacity_executive INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_flights_carrier_id ON flights(carrier_id);
CREATE INDEX IF NOT EXISTS idx_flights_route ON flights(origin, destination);

CREATE TABLE IF NOT EXISTS flight_schedules (
    flight_schedule_id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL REFERENCES flights(flight_id),
    date_of_travel DATE NOT NULL,
    arrival_time TIME NOT NULL,
    departure_time TIME NOT NULL,
    business_class_booked_count INTEGER NOT NULL DEFAULT 0,
    economy_class_booked_count INTEGER NOT NULL DEFAULT 0,
    executive_class_booked_count INTEGER NOT NULL DEFAULT 0,
    version BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_schedule_flight_date UNIQUE (flight_id, date_of_travel)
);
CREATE INDEX IF NOT EXISTS idx_schedule_date ON flight_schedules(date_of_travel);
CREATE INDEX IF NOT EXISTS idx_schedule_flight_date ON flight_schedules(flight_id, date_of_travel);
