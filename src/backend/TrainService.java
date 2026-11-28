package backend;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TrainService {

    public void searchTrains(String source, String destination) {

        String sql = "SELECT train_id, train_name, source, destination, "
                + "total_seats, available_seats, fare "
                + "FROM trains "
                + "WHERE LOWER(TRIM(source)) = LOWER(?) "
                + "AND LOWER(TRIM(destination)) = LOWER(?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, source.trim());
            ps.setString(2, destination.trim());
            System.out.println("DEBUG SQL:"+ps);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                System.out.println("\n===== AVAILABLE TRAINS =====");

                while (rs.next()) {
                    found = true;

                    System.out.println("Train ID: "
                            + rs.getInt("train_id"));
                    System.out.println("Train Name: "
                            + rs.getString("train_name"));
                    System.out.println("Source: "
                            + rs.getString("source"));
                    System.out.println("Destination: "
                            + rs.getString("destination"));
                    System.out.println("Total Seats: "
                            + rs.getInt("total_seats"));
                    System.out.println("Available Seats: "
                            + rs.getInt("available_seats"));
                    System.out.println("Ticket Fare: Rs. "
                            + rs.getDouble("fare"));

                    System.out.println("-------------------------");
                }

                if (!found) {
                    System.out.println("No trains found for this route!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Train search error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}