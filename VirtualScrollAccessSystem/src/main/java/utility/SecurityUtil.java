package utility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public final class SecurityUtil {

    /**
     * Private constructor to prevent instantiation.
     */
    private SecurityUtil() {
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }

    /**
     * Generate a new salt.
     *
     * @return The generated salt.
     */
    public static String saltPassword() {
        return BCrypt.gensalt();
    }

    /**
     * Hash a password using the provided salt.
     *
     * @param password The password to be hashed.
     * @param salt The salt to use for hashing.
     * @return The hashed password.
     */
    public static String hashPassword(final String password, final String salt) {
        if (password == null || salt == null) {
            return null;
        }
        return BCrypt.hashpw(password, salt);
    }

    /**
     * Validate a password against a hashed password.
     *
     * @param password The password to validate.
     * @param salt The salt used for the stored hashed password.
     * @param hashedPassword The hashed password to validate against.
     * @return true if the password is valid, false otherwise.
     */
    public static boolean isValidPassword(
            final String password,
            final String salt,
            final String hashedPassword) {

        if (password == null || salt == null || hashedPassword == null) {
            return false;
        }
        String attemptHashedPassword = hashPassword(password, salt);
        return attemptHashedPassword.equals(hashedPassword);
    }

    /**
     * Validate login credentials against a stored hashed password in a specified table.
     *
     * @param connection The database connection.
     * @param tableName The name of the table containing the login credentials.
     * @param username The username to validate.
     * @param password The password to validate.
     * @return true if the password is valid, false otherwise.
     * @throws SQLException if any SQL operation fails.
     */
    public static boolean validateLogin(
            final Connection connection,
            final String tableName,
            final String username,
            final String password) throws SQLException {

        String sqlQuery = "SELECT password, salt FROM " + tableName + " WHERE username = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery)) {
            preparedStatement.setString(1, username);
            ResultSet rs = preparedStatement.executeQuery();

            if (rs.next()) {
                String storedHashedPassword = rs.getString("password");
                String storedSalt = rs.getString("salt");
                return isValidPassword(password, storedSalt, storedHashedPassword);
            }
            return false;
        }
    }
}
