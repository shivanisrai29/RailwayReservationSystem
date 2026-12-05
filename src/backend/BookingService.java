package backend;

import db.DBConnection;
import model.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BookingService {

    public boolean saveBooking(Booking booking, int userId)
            throws SQLException {

        String checkSql =
                "SELECT available_seats FROM trains "
                + "WHERE train_id = ? FOR UPDATE";

        String bookingSql =
                "INSERT INTO bookings "
                + "(pnr, user_id, train_id, journey_date, "
                + "source, destination, total_fare, booking_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String passengerSql =
                "INSERT INTO passengers "
                + "(booking_id, seat_number, passenger_name, age, gender) "
                + "VALUES (?, ?, ?, ?, ?)";

        String updateSql =
                "UPDATE trains SET available_seats = "
                + "available_seats - ? WHERE train_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int trainId = Integer.parseInt(booking.trainNumber);

                // Check available seats
                try (PreparedStatement ps =
                        con.prepareStatement(checkSql)) {

                    ps.setInt(1, trainId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()
                                || rs.getInt("available_seats")
                                < booking.passengers.size()) {
                            throw new SQLException(
                                    "Not enough seats available.");
                        }
                    }
                }

                // Convert date from dd-MM-yyyy to SQL date
                LocalDate journeyDate = LocalDate.parse(
                        booking.date,
                        DateTimeFormatter.ofPattern("dd-MM-yyyy")
                );

                // Save booking
                int bookingId;

                try (PreparedStatement ps = con.prepareStatement(
                        bookingSql,
                        PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, booking.pnr);
                    ps.setInt(2, userId);
                    ps.setInt(3, trainId);
                    ps.setDate(4, Date.valueOf(journeyDate));
                    ps.setString(5, booking.source);
                    ps.setString(6, booking.destination);
                    ps.setInt(7, booking.total);
                    ps.setString(8, "CONFIRMED");

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not generate booking ID.");
                        }
                        bookingId = keys.getInt(1);
                    }
                }

                // Save passengers
                try (PreparedStatement ps =
                        con.prepareStatement(passengerSql)) {

                    for (String[] p : booking.passengers) {
                        ps.setInt(1, bookingId);
                        ps.setString(2, p[0]);
                        ps.setString(3, p[1]);
                        ps.setInt(4, Integer.parseInt(p[2]));
                        ps.setString(5, p[3]);
                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // Reduce available seats
                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {

                    ps.setInt(1, booking.passengers.size());
                    ps.setInt(2, trainId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (Exception ex) {
                con.rollback();

                if (ex instanceof SQLException) {
                    throw (SQLException) ex;
                }

                throw new SQLException(
                        "Booking failed.", ex);

            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}