package backend;

import db.DBConnection;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PNRService {

    private static final SecureRandom random = new SecureRandom();

    public String generatePNR() throws SQLException {

        String sql = "SELECT pnr FROM bookings WHERE pnr = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            while (true) {

                StringBuilder number = new StringBuilder();

                number.append(1 + random.nextInt(9));

                for (int i = 1; i < 10; i++) {
                     number.append(random.nextInt(10));
                }

String pnr = number.toString();

                ps.setString(1, pnr);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return pnr;
                    }
                }
            }
        }
    }
}