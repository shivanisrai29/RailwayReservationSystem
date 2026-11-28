package backend;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;
import java.security.MessageDigest;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class LoginService {

    // Verify password
    private boolean verifyPassword(
            String password, String storedHash)
            throws Exception {

        String[] parts = storedHash.split("\\$");

        if (parts.length != 3) {
            return false;
        }

        int iterations = Integer.parseInt(parts[0]);

        byte[] salt = Base64.getDecoder()
                .decode(parts[1]);

        byte[] expectedHash = Base64.getDecoder()
                .decode(parts[2]);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                expectedHash.length * 8
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                        "PBKDF2WithHmacSHA256");

        byte[] actualHash =
                factory.generateSecret(spec).getEncoded();

        spec.clearPassword();

        return MessageDigest.isEqual(
                expectedHash, actualHash);
    }

    // Login method
    public boolean login(
            String username, String password) {

        String sql =
            "SELECT password FROM users WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash =
                            rs.getString("password");

                    if (verifyPassword(password, storedHash)) {

                        System.out.println(
                                "Login Successful!");

                        return true;
                    }
                }

                System.out.println(
                        "Invalid username or password!");

            }

        } catch (Exception e) {

            System.out.println(
                    "Login error: " + e.getMessage());
        }

        return false;
    }
}