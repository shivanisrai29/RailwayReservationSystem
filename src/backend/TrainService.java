package backend;

import db.DBConnection;
import model.Train;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TrainService {

    public List<Train> searchTrains(String source, String destination)
            throws SQLException {

        List<Train> trains = new ArrayList<>();

        String sql = "SELECT train_id, train_name, "
                + "departure_time, arrival_time, duration, fare "
                + "FROM trains "
                + "WHERE LOWER(TRIM(source)) = LOWER(?) "
                + "AND LOWER(TRIM(destination)) = LOWER(?) "
                + "AND available_seats > 0";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, source.trim());
            ps.setString(2, destination.trim());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String trainNumber =
                            String.valueOf(rs.getInt("train_id"));

                    String trainName =
                            rs.getString("train_name");

                    String departure =
                            rs.getTime("departure_time").toString()
                                    .substring(0, 5);

                    String arrival =
                            rs.getTime("arrival_time").toString()
                                    .substring(0, 5);

                    String duration =
                            rs.getString("duration");

                    int fare =
                            (int) Math.round(rs.getDouble("fare"));

                    Train train = new Train(
                            trainNumber,
                            trainName,
                            departure,
                            arrival,
                            duration,
                            fare
                    );

                    trains.add(train);
                }
            }
        }

        return trains;
    }
}