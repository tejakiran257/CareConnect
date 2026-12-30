-- CareConnect MySQL Schema Reference
-- Note: Hibernate ddl-auto=update creates/updates these tables automatically.

CREATE DATABASE IF NOT EXISTS careconnect;
USE careconnect;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS companion_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    vehicle_model VARCHAR(100) NOT NULL,
    vehicle_number VARCHAR(30) NOT NULL,
    languages VARCHAR(150) NOT NULL,
    city VARCHAR(80) NOT NULL,
    hourly_rate DECIMAL(10, 2) NOT NULL,
    bio VARCHAR(500),
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    average_rating DECIMAL(3, 2) NOT NULL DEFAULT 0.00,
    total_reviews INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_companion_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS elder_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    family_user_id BIGINT NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    mobility_notes VARCHAR(255),
    medical_conditions VARCHAR(500),
    emergency_contact VARCHAR(30) NOT NULL,
    home_address VARCHAR(300) NOT NULL,
    CONSTRAINT fk_elder_family FOREIGN KEY (family_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS trips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    family_user_id BIGINT NOT NULL,
    elder_id BIGINT NOT NULL,
    companion_id BIGINT NOT NULL,
    pickup_address VARCHAR(300) NOT NULL,
    hospital_name VARCHAR(150) NOT NULL,
    hospital_address VARCHAR(300) NOT NULL,
    scheduled_start DATETIME NOT NULL,
    scheduled_end DATETIME NOT NULL,
    special_instructions VARCHAR(500),
    status VARCHAR(30) NOT NULL,
    pickup_otp VARCHAR(6) NOT NULL,
    total_fare DECIMAL(10, 2) NOT NULL,
    booked_at DATETIME NOT NULL,
    confirmed_at DATETIME,
    picked_up_at DATETIME,
    at_hospital_at DATETIME,
    completed_at DATETIME,
    cancelled_at DATETIME,
    CONSTRAINT fk_trip_family FOREIGN KEY (family_user_id) REFERENCES users(id),
    CONSTRAINT fk_trip_elder FOREIGN KEY (elder_id) REFERENCES elder_profiles(id),
    CONSTRAINT fk_trip_companion FOREIGN KEY (companion_id) REFERENCES companion_profiles(id)
);

CREATE INDEX idx_trips_companion_window ON trips(companion_id, status, scheduled_start, scheduled_end);

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL UNIQUE,
    razorpay_order_id VARCHAR(100) NOT NULL UNIQUE,
    razorpay_payment_id VARCHAR(100),
    razorpay_signature VARCHAR(255),
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    paid_at DATETIME,
    CONSTRAINT fk_payment_trip FOREIGN KEY (trip_id) REFERENCES trips(id)
);

CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL UNIQUE,
    family_user_id BIGINT NOT NULL,
    companion_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(600),
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_review_trip FOREIGN KEY (trip_id) REFERENCES trips(id),
    CONSTRAINT fk_review_family FOREIGN KEY (family_user_id) REFERENCES users(id),
    CONSTRAINT fk_review_companion FOREIGN KEY (companion_id) REFERENCES companion_profiles(id)
);
