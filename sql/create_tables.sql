USE RailwayDB;

-- 1. Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id),
    UNIQUE KEY email (email),
    UNIQUE KEY username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Trains table
CREATE TABLE IF NOT EXISTS trains (
    train_id INT NOT NULL AUTO_INCREMENT,
    train_name VARCHAR(100) NOT NULL,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    departure_time TIME DEFAULT NULL,
    arrival_time TIME DEFAULT NULL,
    duration VARCHAR(30) DEFAULT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    fare DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (train_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Bookings table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id INT NOT NULL AUTO_INCREMENT,
    pnr VARCHAR(20) NOT NULL,
    user_id INT NOT NULL,
    train_id INT NOT NULL,
    journey_date DATE NOT NULL,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    total_fare DECIMAL(10,2) NOT NULL,
    booking_status VARCHAR(20) DEFAULT 'CONFIRMED',
    PRIMARY KEY (booking_id),
    UNIQUE KEY pnr (pnr),
    KEY user_id (user_id),
    KEY train_id (train_id),
    CONSTRAINT bookings_ibfk_1
        FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT bookings_ibfk_2
        FOREIGN KEY (train_id) REFERENCES trains(train_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Passengers table
CREATE TABLE IF NOT EXISTS passengers (
    passenger_id INT NOT NULL AUTO_INCREMENT,
    booking_id INT NOT NULL,
    seat_number VARCHAR(20) NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20) DEFAULT NULL,
    PRIMARY KEY (passenger_id),
    KEY booking_id (booking_id),
    CONSTRAINT passengers_ibfk_1
        FOREIGN KEY (booking_id)
        REFERENCES bookings(booking_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;