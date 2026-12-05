package backend;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserService {

    // Register user with hashed password
    public boolean registerUser(String name, String email,
                                String username, String password)
                                throws SQLException {

        String sql = "INSERT INTO users "
                + "(full_name, email, username, password_hash) "
                + "VALUES (?, ?, ?, ?)";

        String hashedPassword =
                PasswordUtil.hashPassword(password);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, username);
            ps.setString(4, hashedPassword);

            return ps.executeUpdate() > 0;
        }
    }

    // Login user and verify password
    public boolean loginUser(String username, String password)
            throws SQLException {

        String sql = "SELECT user_id, full_name, email, password_hash "
                + "FROM users "
                + "WHERE LOWER(TRIM(username)) = LOWER(TRIM(?))";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int userId = rs.getInt("user_id");

                    String storedPassword =
                            rs.getString("password_hash");

                    boolean valid;

                    if (storedPassword.startsWith("PBKDF2$")) {

                        valid = PasswordUtil.verifyPassword(
                                password, storedPassword);

                    } else {

                        // Support existing plain-text accounts temporarily
                        valid = storedPassword.equals(password);

                        if (valid) {

                            // Upgrade old password to secure hash
                            String hashedPassword =
                                    PasswordUtil.hashPassword(password);

                            String updateSql =
                                    "UPDATE users SET password_hash = ? "
                                    + "WHERE user_id = ?";

                            try (PreparedStatement update =
                                    con.prepareStatement(updateSql)) {

                                update.setString(1, hashedPassword);
                                update.setInt(2, userId);
                                update.executeUpdate();
                            }
                        }
                    }

                    if (valid) {

                        utils.Session.userId = userId;
                        utils.Session.username = username;
                        utils.Session.fullName =
                                rs.getString("full_name");
                        utils.Session.email =
                                rs.getString("email");

                        return true;
                    }
                }
            }
        }

        return false;
    }
}