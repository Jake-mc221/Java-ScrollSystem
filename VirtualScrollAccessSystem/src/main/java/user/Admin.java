package user;

import database.DatabaseHelper;
import utility.SecurityUtil;
import utility.MenuUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class Admin extends User {
    private static Admin instance;
    private final DatabaseHelper dbHelper = new DatabaseHelper();

    private Admin(String username, String password, String fullName,
                  String emailAddress, int phoneNumber) throws SQLException {
        super(username, password, fullName, emailAddress, phoneNumber);
    }

    public static Admin getInstance(String username, String password, String fullName,
                                    String emailAddress, int phoneNumber) throws SQLException {
        if(instance == null) {
            instance = new Admin(username, password, fullName, emailAddress, phoneNumber);
        }
        return instance;
    }

    /**
     * Displays a list of all registered users and their details.
     * Details include User ID, username, full name, email address, phone number, and admin status.
     * This method handles any SQL exceptions that may arise while fetching user data from the database.
     */
    public void viewAllUsers() {
        try {
            List<User> users = this.dbHelper.getUsers();
            StringBuilder content = new StringBuilder();
            for (User user : users) {
                content.append("Username: ").append(user.getUsername()).append("\n")
                        .append("Full Name: ").append(user.getFullName()).append("\n")
                        .append("Email: ").append(user.getEmailAddress()).append("\n")
                        .append("Phone Number: ").append(user.getPhoneNumber()).append("\n")
                        .append("Admin: ").append(user instanceof Admin ? "Yes" : "No").append("\n")
                        .append("\n");
            }
            MenuUtil.displayContent("User List", content.toString());
        } catch (SQLException e) {
            System.err.println("An error occurred while fetching user data: " + e.getMessage());
        }
    }

    public void viewDownloadStatistics() {
        try {
            Map<String, Integer> downloadStats = dbHelper.getDownloadStatistics();
            StringBuilder content = new StringBuilder("Download Statistics:\n");
            for (Map.Entry<String, Integer> entry : downloadStats.entrySet()) {
                content.append("Scroll Name: ").append(entry.getKey()).append(" | Downloads: ").append(entry.getValue()).append("\n");
            }
            MenuUtil.displayContent("Download Statistics", content.toString());
        } catch (SQLException e) {
            System.err.println("An error occurred while fetching download statistics: " + e.getMessage());
        }
    }

    public void viewUploadStatistics() {
        try {
            Map<String, Integer> uploadStats = dbHelper.getUploadStatistics();
            StringBuilder content = new StringBuilder("Upload Statistics:\n");
            for (Map.Entry<String, Integer> entry : uploadStats.entrySet()) {
                content.append("Scroll Name: ").append(entry.getKey()).append(" | Uploads: ").append(entry.getValue()).append("\n");
            }
            MenuUtil.displayContent("Upload Statistics", content.toString());
        } catch (SQLException e) {
            System.err.println("An error occurred while fetching upload statistics: " + e.getMessage());
        }
    }

    public void addUser(String username, String password, String fullName,
                        String emailAddress, int phoneNumber) throws SQLException {

        String salt = SecurityUtil.saltPassword();
        password = SecurityUtil.hashPassword(password,salt);

        dbHelper.addUser(new User(username, password, fullName, emailAddress, phoneNumber), false, salt);
    }

    public void deleteUser(String username) throws SQLException {
        dbHelper.removeUser(username);
    }
}
