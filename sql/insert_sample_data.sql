USE RailwayDB;

-- Insert sample train records.
-- INSERT IGNORE prevents duplicate train IDs.
-- Existing train records and seat availability remain unchanged.

INSERT IGNORE INTO trains
(train_id, train_name, source, destination,
 departure_time, arrival_time, duration,
 total_seats, available_seats, fare)
VALUES
(1, 'Shatabdi Express', 'Bengaluru', 'Chennai',
 '06:00:00', '11:00:00', '5h', 100, 100, 750.00),

(2, 'Intercity Express', 'Bengaluru', 'Chennai',
 '08:30:00', '14:00:00', '5h 30m', 120, 120, 550.00),

(3, 'Superfast Express', 'Bengaluru', 'Chennai',
 '14:00:00', '19:30:00', '5h 30m', 150, 150, 600.00),

(4, 'Express Special', 'Bengaluru', 'Chennai',
 '21:00:00', '03:00:00', '6h', 100, 100, 450.00);