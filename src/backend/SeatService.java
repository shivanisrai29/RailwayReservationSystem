
package backend;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SeatService {

    // Display all seats for a particular train
    public void displaySeats(int trainId) {

        String sql = "SELECT seat_id, seat_number, seat_status "
                   + "FROM seats WHERE train_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trainId);

            ResultSet rs = ps.executeQuery();

            System.out.println("===== SEAT DETAILS =====");

            while (rs.next()) {
                System.out.println(
                    "Seat ID: " + rs.getInt("seat_id")
                    + " | Seat Number: " + rs.getString("seat_number")
                    + " | Status: " + rs.getString("seat_status")
                );
            }

            rs.close();

        } catch (SQLException e) {
            System.out.println("Error displaying seats: " + e.getMessage());
        }
    }

    // Check whether a seat is available
    public boolean isSeatAvailable(int seatId) {

        String sql = "SELECT seat_status FROM seats WHERE seat_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, seatId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return "AVAILABLE".equalsIgnoreCase(
                    rs.getString("seat_status")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error checking seat: " + e.getMessage());
        }

        return false;
    }

    // Mark a seat as booked
    public boolean bookSeat(int seatId) {

        String sql = "UPDATE seats SET seat_status = 'BOOKED' "
                   + "WHERE seat_id = ? AND seat_status = 'AVAILABLE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, seatId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error booking seat: " + e.getMessage());
        }

        return false;
    }

    // Make a booked seat available again
    public boolean cancelSeat(int seatId) {

        String sql = "UPDATE seats SET seat_status = 'AVAILABLE' "
                   + "WHERE seat_id = ? AND seat_status = 'BOOKED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, seatId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error cancelling seat: " + e.getMessage());
        }

        return false;
    }
}