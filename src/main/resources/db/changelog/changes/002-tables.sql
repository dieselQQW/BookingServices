--liquibase formatted SQL
--changeset booking:002

CREATE TABLE customers (
    customer_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(120) NOT NULL,
    last_name VARCHAR(120) NOT NULL,
    patronymic VARCHAR(120),
    birth_date DATE NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone_num VARCHAR(12) NOT NULL UNIQUE
);

CREATE TABLE trips (
    trip_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    trip_num VARCHAR(10) NOT NULL,
    train_type train_type_enum NOT NULL,
    status trip_status_enum NOT NULL,
    departure_city VARCHAR(100) NOT NULL,
    arrival_city VARCHAR(100) NOT NULL,
    departure_date TIMESTAMP NOT NULL,
    arrival_date TIMESTAMP NOT NULL,
    price NUMERIC(12, 2) NOT NULL CHECK (price > 0),
    UNIQUE (trip_num, departure_date),
	CHECK (arrival_date > departure_date)
);

CREATE TABLE bookings (
    booking_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    booking_number UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    customer_id INTEGER NOT NULL,
    trip_id INTEGER NOT NULL,
    booking_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_price NUMERIC(12, 2) NOT NULL CHECK (total_price > 0),
    status booking_status_enum NOT NULL DEFAULT 'PENDING_PAYMENT',
    payment_status payment_status_enum NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_bookings_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    CONSTRAINT fk_bookings_trip FOREIGN KEY (trip_id) REFERENCES trips(trip_id)
);

CREATE TABLE tickets (
    ticket_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ticket_number UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    booking_id INTEGER NOT NULL UNIQUE,
    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ticket_status_enum NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_tickets_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
);