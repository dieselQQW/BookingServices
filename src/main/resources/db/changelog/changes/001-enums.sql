--liquibase formatted SQL
--changeset booking:001

CREATE TYPE train_type_enum AS ENUM ('SUBURBAN', 'LONG_DISTANCE');
CREATE TYPE trip_status_enum AS ENUM ('SCHEDULED', 'DEPARTED', 'COMPLETED', 'CANCELLED');
CREATE TYPE booking_status_enum AS ENUM ('PENDING_PAYMENT', 'CONFIRMED', 'CANCELLED');
CREATE TYPE payment_status_enum AS ENUM ('PENDING', 'PAID', 'FAILED', 'CANCELLED');
CREATE TYPE ticket_status_enum AS ENUM ('ACTIVE', 'USED', 'CANCELLED');
