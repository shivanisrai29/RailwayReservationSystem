package backend;

import db.DBConnection;
import model.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookingHistoryService {

    public List<Booking> getBookingHistory(int userId)
            throws SQLException {

        List<Booking> bookingList = new ArrayList<>();

        String sql =
            "SELECT b.pnr, b.train_id, t.train_name, " +
            "b.source, b.destination, " +
            "DATE_FORMAT(b.journey_date, '%d-%m-%Y') AS journey_date, " +
            "t.departure_time, t.arrival_time, " +
            "b.total_fare, b.booking_status, " +
            "p.seat_number, p.passenger_name, p.age, p.gender " +
            "FROM bookings b " +
            "JOIN trains t ON b.train_id = t.train_id " +
            "LEFT JOIN passengers p ON b.booking_id = p.booking_id " +
            "WHERE b.user_id = ? " +
            "ORDER BY b.booking_id DESC, p.passenger_id";

        Map<String, Booking> bookingMap = new LinkedHashMap<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String pnr = rs.getString("pnr");

                    Booking booking = bookingMap.get(pnr);

                    if (booking == null) {

                        List<String[]> passengers =
                                new ArrayList<>();

                        booking = new Booking(
                            pnr,
                            String.valueOf(rs.getInt("train_id")),
                            rs.getString("train_name"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            rs.getString("journey_date"),
                            rs.getString("departure_time"),
                            rs.getString("arrival_time"),
                            passengers,
                            rs.getInt("total_fare")
                        );

                        booking.status =
                                rs.getString("booking_status");

                        bookingMap.put(pnr, booking);
                    }

                    String passengerName =
                            rs.getString("passenger_name");

                    if (passengerName != null) {

                        String[] passenger = {
                            rs.getString("seat_number"),
                            passengerName,
                            String.valueOf(rs.getInt("age")),
                            rs.getString("gender")
                        };

                        booking.passengers.add(passenger);
                    }
                }
            }
        }

        bookingList.addAll(bookingMap.values());

        return bookingList;
    }
}
