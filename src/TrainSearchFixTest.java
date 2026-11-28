import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TrainSearchFixTest {

    public static void main(String[] args) {

        String source = "Mangalore";
        String destination = "Bangalore";

        String sql = "SELECT * FROM trains "
                + "WHERE LOWER(TRIM(source)) = LOWER(?) "
                + "AND LOWER(TRIM(destination)) = LOWER(?)";

        try (Connection con = DBConnection.getConnection()) {

            System.out.println("Database connected successfully!");

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, source.trim());
            ps.setString(2, destination.trim());

            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("\nTRAIN FOUND!");
                System.out.println("Train ID: " + rs.getInt("train_id"));
                System.out.println("Train Name: " + rs.getString("train_name"));
                System.out.println("Source: " + rs.getString("source"));
                System.out.println("Destination: " + rs.getString("destination"));
                System.out.println("Total Seats: " + rs.getInt("total_seats"));
                System.out.println("Available Seats: " + rs.getInt("available_seats"));
                System.out.println("Fare: Rs. " + rs.getDouble("fare"));
            }

            if (!found) {
                System.out.println("No matching train found!");
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            System.out.println("Error occurred:");
            e.printStackTrace();
        }
    }
}