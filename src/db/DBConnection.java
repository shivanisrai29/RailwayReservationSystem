package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/RailwayDB";

    public static Connection getConnection()
            throws SQLException {

        String user = System.getenv("RAILWAY_DB_USER");
        String password = System.getenv("RAILWAY_DB_PASSWORD");

        if (user == null || password == null) {
            throw new SQLException(
                "Database environment variables are missing."
            );
        }

        return DriverManager.getConnection(
                URL, user, password
        );
    }

    public static void main(String[] args) {

        try (Connection con = getConnection()) {

            System.out.println("Railway Database Connected Successfully! "+ con.getCatalog());

        } catch (SQLException e) {

            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}
