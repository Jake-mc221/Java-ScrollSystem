package database;

import scroll.Scroll;
import user.User;
import user.Admin;

import java.sql.*;
import java.util.*;

public class DatabaseHelper {
    private Connection connection;

    private void connect() throws SQLException {
        String DB_NAME = "database.db";
        connection = DriverManager.getConnection("jdbc:sqlite:" + DB_NAME);
    }

    public void ensureUsersTable() throws SQLException {
        String sql =
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username VARCHAR(50) NOT NULL UNIQUE," +
                        "fullName VARCHAR(50) NOT NULL," +
                        "password VARCHAR(50) NOT NULL," +
                        "salt VARCHAR(50) NOT NULL," +
                        "emailAddress VARCHAR(50) NOT NULL," +
                        "phoneNumber VARCHAR(10) NOT NULL," +
                        "isAdmin VARCHAR(50) NOT NULL)";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void ensureScrollsTable() throws SQLException {
        String sql =
                "CREATE TABLE IF NOT EXISTS scrolls (" +
                        "Id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "scrollName VARCHAR(50) NOT NULL," +
                        "binaryFile BLOB NOT NULL," +
                        "uploaderId INTEGER NOT NULL," +
                        "uploadDate DATETIME DEFAULT CURRENT_TIMESTAMP," +
                        "FOREIGN KEY (uploaderId) REFERENCES users(id))";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void ensureScrollDownloadsTable() throws SQLException {
        String sql =
                "CREATE TABLE IF NOT EXISTS scrollDownloads (" +
                        "scrollId INTEGER PRIMARY KEY," +
                        "downloadCount INT DEFAULT 0," +
                        "FOREIGN KEY (scrollId) REFERENCES scrolls(Id))";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void ensureScrollUploadsTable() throws SQLException {
        String sql =
                "CREATE TABLE IF NOT EXISTS ScrollUploadsTable (" +
                        "scrollId INTEGER PRIMARY KEY," +
                        "uploadCount INT DEFAULT 0," +
                        "FOREIGN KEY (scrollId) REFERENCES scrolls(Id))";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void addUser(User user, boolean isAdmin, String salt) throws SQLException {
        String username = user.getUsername();
        String fullName = user.getFullName();
        String password = user.getPassword();
        String email = user.getEmailAddress();
        String phoneNumber = String.format("%010d", user.getPhoneNumber());
        String admin = isAdmin ? "yes" : "no";

        String sql = "INSERT INTO users (username, fullName, password, salt, emailAddress, phoneNumber, isAdmin) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, fullName);
            preparedStatement.setString(3, password);
            preparedStatement.setString(4, salt);
            preparedStatement.setString(5, email);
            preparedStatement.setString(6, phoneNumber);
            preparedStatement.setString(7, admin);
            preparedStatement.executeUpdate();

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    user.setUserId(generatedId);
                }
                else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }
        }
    }

    public void addScroll(Scroll scroll, int uploaderId) throws SQLException {
        String query = "INSERT INTO Scrolls (ScrollName, BinaryFile, uploaderId) VALUES (?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, scroll.getScrollName());
            preparedStatement.setBytes(2, scroll.getBinaryFile());
            preparedStatement.setInt(3, uploaderId);
            preparedStatement.executeUpdate();

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    scroll.setScrollID(generatedId);
                }
                else {
                    throw new SQLException("Creating scroll failed, no ID obtained.");
                }
            }
        }
    }

    public void removeScroll(int Id) throws SQLException {
        String sql = "DELETE FROM scrolls WHERE Id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, Id);
            preparedStatement.executeUpdate();
        }
    }

    public void removeUser(String username) throws SQLException{
        String sql = "DELETE FROM users WHERE username = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            preparedStatement.executeUpdate();
        }
    }

    public List<Scroll> getScrolls() throws SQLException {
        List<Scroll> scrolls = new ArrayList<>();

        String sql = "SELECT Id, scrollName, binaryFile FROM scrolls";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet rs = preparedStatement.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("Id");
                String scrollName = rs.getString("scrollName");
                byte[] binaryFile = rs.getBytes("binaryFile");

                Scroll scroll = new Scroll(scrollName, binaryFile);
                scroll.setScrollID(id);
                scrolls.add(scroll);
            }
        }
        return scrolls;
    }

    public List<User> getUsers() throws SQLException {
        List<User> users = new ArrayList<>();

        String sql = "SELECT id, username, fullName, password, salt, emailAddress, phoneNumber, isAdmin FROM users";  // Updated to select 'id'

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet rs = preparedStatement.executeQuery();

            while (rs.next()) {
                int userId = rs.getInt("id");
                String username = rs.getString("username");
                String fullName = rs.getString("fullName");
                String password = rs.getString("password");
                String email = rs.getString("emailAddress");
                String phoneNumberStr = rs.getString("phoneNumber");
                int phoneNumber = Integer.parseInt(phoneNumberStr.replaceAll("\\s",""));
                boolean isAdmin = rs.getString("isAdmin").equalsIgnoreCase("yes");

                if (isAdmin) {
                    Admin admin = Admin.getInstance(username, password, fullName, email, phoneNumber);
                    admin.setUserId(userId);
                    users.add(admin);
                } else {
                    User user = new User(username, password, fullName, email, phoneNumber);
                    user.setUserId(userId);
                    users.add(user);
                }
            }
        }
        return users;
    }

    public String getSalt(String username) {
        String sqlQuery = "SELECT salt FROM users WHERE username = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery)) {
            preparedStatement.setString(1, username);
            ResultSet rs = preparedStatement.executeQuery();
            if (rs.next()) {
                return rs.getString("salt");
            }
        } catch (SQLException e) {
            System.err.println("SQLException occurred while retrieving the salt: " + e.getMessage());
        }
        return null;
    }

    public Map<String, Integer> getDownloadStatistics() throws SQLException {
        Map<String, Integer> downloadStats = new HashMap<>();

        String sql = "SELECT s.scrollName, d.downloadCount " +
                "FROM scrolls s " +
                "LEFT JOIN scrollDownloads d ON s.Id = d.scrollId";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet rs = preparedStatement.executeQuery();

            while (rs.next()) {
                String scrollName = rs.getString("scrollName");
                int downloadCount = rs.getInt("downloadCount");
                downloadStats.put(scrollName, downloadCount);
            }
        }
        return downloadStats;
    }

    public Map<String, Integer> getUploadStatistics() throws SQLException {
        Map<String, Integer> uploadStats = new HashMap<>();
        String sql = "SELECT s.scrollName, u.uploadCount " +
                "FROM scrolls s " +
                "JOIN scrollUploads u ON s.Id = u.scrollId";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet rs = preparedStatement.executeQuery();
            while (rs.next()) {
                String scrollName = rs.getString("scrollName");
                int uploadCount = rs.getInt("uploadCount");
                uploadStats.put(scrollName, uploadCount);
            }
        }
        return uploadStats;
    }


    public void incrementDownloadCount(int scrollId) throws SQLException {
        String checkSql = "SELECT downloadCount FROM scrollDownloads WHERE scrollId = ?";
        int currentCount = 0;
        try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {
            checkStatement.setInt(1, scrollId);
            ResultSet rs = checkStatement.executeQuery();
            if (rs.next()) {
                currentCount = rs.getInt("downloadCount");
            }
        }

        if (currentCount > 0) {
            String updateSql = "UPDATE scrollDownloads SET downloadCount = ? WHERE scrollId = ?";
            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setInt(1, currentCount + 1);
                updateStatement.setInt(2, scrollId);
                updateStatement.executeUpdate();
            }
        } else {
            String insertSql = "INSERT INTO scrollDownloads (scrollId, downloadCount) VALUES (?, 1)";
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setInt(1, scrollId);
                insertStatement.executeUpdate();
            }
        }
    }

    public void incrementUploadCount(int scrollId) throws SQLException {
        String checkSql = "SELECT uploadCount FROM ScrollUploadsTable WHERE scrollId = ?";
        int currentCount = 0;
        try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {
            checkStatement.setInt(1, scrollId);
            ResultSet rs = checkStatement.executeQuery();
            if (rs.next()) {
                currentCount = rs.getInt("uploadCount");
            }
        }

        if (currentCount > 0) {
            String updateSql = "UPDATE ScrollUploadsTable SET uploadCount = ? WHERE scrollId = ?";
            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setInt(1, currentCount + 1);
                updateStatement.setInt(2, scrollId);
                updateStatement.executeUpdate();
            }
        } else {
            String insertSql = "INSERT INTO ScrollUploadsTable (scrollId, uploadCount) VALUES (?, 1)";
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setInt(1, scrollId);
                insertStatement.executeUpdate();
            }
        }
    }

    public void updatePassword(String username, String hashedPassword) {
        String sqlQuery = "UPDATE users SET password = ? WHERE username = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery)) {
            preparedStatement.setString(1, hashedPassword);
            preparedStatement.setString(2, username);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQLException occurred while updating the password: " + e.getMessage());
        }
    }

    /**
     * Gets the current database connection.
     *
     * @return The current database connection.
     */
    public Connection getConnection() {
        return connection;
    }

    public void deleteScrollTable() throws SQLException {
        String sql = "DROP TABLE IF EXISTS scrolls";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void deleteUsersTable() throws SQLException {
        String sql = "DROP TABLE IF EXISTS users";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void deleteScrollDownloadsTable() throws SQLException {
        String sql = "DROP TABLE IF EXISTS scrollDownloads";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void deleteScrollUploadsTable() throws SQLException {
        String sql = "DROP TABLE IF EXISTS ScrollUploads";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }



    public void switchDatabase(String name) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + name);
        ensureUsersTable();
        ensureScrollsTable();
        ensureScrollDownloadsTable();
        ensureScrollUploadsTable();
    }

    public DatabaseHelper() throws SQLException {
        connect();
        ensureUsersTable();
        ensureScrollsTable();
        ensureScrollDownloadsTable();
        ensureScrollUploadsTable();
        //deleteScrollTable();

    }
}
