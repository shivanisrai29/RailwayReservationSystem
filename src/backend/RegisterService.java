package backend;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.security.SecureRandom;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.SecretKeyFactory;
import java.util.Base64;

public class RegisterService {

    // Secure password hashing
    private String hashPassword(String password)
            throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            salt,
            120000,
            256
        );

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA256"
            );

        byte[] hash = factory.generateSecret(spec)
                             .getEncoded();

        spec.clearPassword();

        return "120000$" +
            Base64.getEncoder().encodeToString(salt) +
            "$" +
            Base64.getEncoder().encodeToString(hash);
    }

    // Register passenger
    public boolean register(
            String username,
            String email,
            String password) {

        if (username == null || username.trim().isEmpty()
                || username.length() > 50
                || email == null || !email.contains("@")
                || email.length() > 100
                || password == null || password.length() < 8) {

            System.out.println("Invalid registration details!");
            return false;
        }

        String sql =
            "INSERT INTO users (username, password, email) " +
            "VALUES (?, ?, ?)";

        try {
            String hashedPassword = hashPassword(password);

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps =
                     con.prepareStatement(sql)) {

                ps.setString(1, username.trim());
                ps.setString(2, hashedPassword);
                ps.setString(3, email.trim());

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println(
                        "Registration Successful!"
                    );
                    return true;
                }
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                System.out.println(
                    "Username or email already exists!"
                );
            } else {
                System.out.println(
                    "Database error: " + e.getMessage()
                );
            }

        } catch (Exception e) {

            System.out.println(
                "Password hashing error: " + e.getMessage()
            );
        }

        return false;
    }
}
