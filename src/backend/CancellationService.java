package backend;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CancellationService {

    public boolean cancelBooking(String pnr, int userId)
            throws SQLException {

        String findSql =
            "SELECT booking_id, train_id, booking_status " +
            "FROM bookings WHERE pnr = ? AND user_id = ? FOR UPDATE";

        String countSql =
            "SELECT COUNT(*) FROM passengers WHERE booking_id = ?";

        String seatSql =
            "UPDATE trains SET available_seats = " +
            "LEAST(total_seats, available_seats + ?) " +
            "WHERE train_id = ?";

        String cancelSql =
            "UPDATE bookings SET booking_status = 'CANCELLED' " +
            "WHERE booking_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int bookingId;
                int trainId;
                int passengerCount;

                try (PreparedStatement ps =
                        con.prepareStatement(findSql)) {

                    ps.setString(1, pnr);
                    ps.setInt(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        bookingId = rs.getInt("booking_id");
                        trainId = rs.getInt("train_id");

                        String status =
                                rs.getString("booking_status");

                        if ("CANCELLED".equalsIgnoreCase(status)) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(countSql)) {

                    ps.setInt(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        passengerCount = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(seatSql)) {

                    ps.setInt(1, passengerCount);
                    ps.setInt(2, trainId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        con.prepareStatement(cancelSql)) {

                    ps.setInt(1, bookingId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException ex) {
                con.rollback();
                throw ex;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
