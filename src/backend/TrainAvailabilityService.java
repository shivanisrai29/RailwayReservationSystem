package backend;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TrainAvailabilityService {

    // Display seat availability for a train
    public void checkAvailability(int trainId) {

        String sql = "SELECT train_name, total_seats, available_seats "
                   + "FROM trains WHERE train_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trainId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("===== TRAIN AVAILABILITY =====");
                    System.out.println("Train ID: " + trainId);
                    System.out.println("Train Name: " + rs.getString("train_name"));
                    System.out.println("Total Seats: " + rs.getInt("total_seats"));
                    System.out.println("Available Seats: " + rs.getInt("available_seats"));

                    if (rs.getInt("available_seats") > 0) {
                        System.out.println("Status: Seats Available");
                    } else {
                        System.out.println("Status: No Seats Available");
                    }

                } else {
                    System.out.println("Train not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Availability Error: " + e.getMessage());
        }
    }
}