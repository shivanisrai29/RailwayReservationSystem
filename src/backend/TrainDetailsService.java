
package backend;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TrainDetailsService {

    public static void getTrainDetails(int trainId) {

        String sql = "SELECT * FROM trains WHERE train_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trainId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("----- TRAIN DETAILS -----");
                    System.out.println("Train ID: " + rs.getInt("train_id"));
                    System.out.println("Train Name: " + rs.getString("train_name"));
                    System.out.println("Source: " + rs.getString("source"));
                    System.out.println("Destination: " + rs.getString("destination"));
                    System.out.println("Total Seats: " + rs.getInt("total_seats"));
                    System.out.println("Available Seats: " + rs.getInt("available_seats"));
                    System.out.println("Ticket Fare: Rs. " + rs.getDouble("fare"));

                } else {
                    System.out.println("Train not found!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
