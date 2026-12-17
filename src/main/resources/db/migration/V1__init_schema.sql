CREATE TABLE IF NOT EXISTS users (
    user_id BIGSERIAL PRIMARY KEY,
    user_name VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    customer_category VARCHAR(20),
    phone BIGINT NOT NULL,
    email_id VARCHAR(255) NOT NULL UNIQUE,
    address1 VARCHAR(255),
    address2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    zip_code BIGINT,
    dob DATE,
    is_logined BOOLEAN NOT NULL DEFAULT FALSE,
    token_version INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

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

CREATE TABLE IF NOT EXISTS flight_bookings (
    booking_id BIGSERIAL PRIMARY KEY,
    flight_id BIGINT NOT NULL REFERENCES flights(flight_id),
    user_id BIGINT NOT NULL REFERENCES users(user_id),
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
CREATE INDEX IF NOT EXISTS idx_bookings_flight_date_status ON flight_bookings(flight_id, date_of_travel, booking_status);
