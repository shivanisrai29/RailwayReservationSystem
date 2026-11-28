package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
    "jdbc:mysql://127.0.0.1:3306/RailwayDB";

    private static final String USER =
        "railway_app";

    private static final String PASSWORD =
        "RailwayApp123!";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }

    public static void main(String[] args) {

        try (Connection con = getConnection()) {

            System.out.println(
                "Railway Database Connected Successfully!"
            );
            var ps = con.prepareStatement("SELECT train_id, train_name, source, destination FROM trains");

            var rs = ps.executeQuery();

            while (rs.next()) {
                 System.out.println(
                      rs.getInt("train_id") + " | "
                      + rs.getString("train_name") + " | "
                      + rs.getString("source") + " | "
                      + rs.getString("destination")
    );
}

        } catch (SQLException e) {

            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}
