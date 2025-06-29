package main;

import database.DatabaseHelper;
import scroll.*;
import user.*;
import utility.SecurityUtil;
import utility.MenuUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;
import java.util.*;
import javax.swing.*;



public class Main {

    /**
     * This ArrayList stores a collection of user.User objects.
     */
    public static ArrayList<User> data = new ArrayList<>();
    
    /**
     * A private static Scanner object used for reading input from the standard input (keyboard).
     * It is responsible for capturing user input through the terminal command line (the UI)
     */
    private static final Scanner scan = new Scanner(System.in);

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    /**
     * A private static boolean flag that represents the login status.
     * When set to true, it indicates that a user is currently logged in;
     * when set to false, it indicates that no user is logged in.
     * This flag is intended to control access to certain functionalities or
     * features based on the login status.
     */
    public static User mainUser;

    private static DatabaseHelper dbHelper;

    private static ScrollMenu scrollMenu;

    static {
        try {
            dbHelper = new DatabaseHelper();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public Main() {
    }

    /**
     * Initiates the user registration process, allowing users to provide their personal
     * information including full name, username, phone number, email address, and password.
     * If the registration is successful, a new user.User object is created and added to the user data.
     * This method includes input validation and confirmation steps to ensure data accuracy.
     * Users can also exit the registration process at any time and return to the initial state.
     */
    public static void startRegistration() throws SQLException {
        String fullName;
        String username;
        int phoneNumber;
        String email;
        String password;

        System.out.println("--- Welcome! Please register now ---");


        while(true){

            fullName = enterFullName();
            username = enterUsername();
            phoneNumber = enterPhoneNumber();
            email = enterEmailAddress();
            password = enterPassword();


            String title = "Please confirm these details:";
            String content =
                    "Username: " + username + "\n"
                    + "Phone number: " + phoneNumber + "\n"
                    + "Email address: " + email;
            MenuUtil.displayContent(title, content);

            System.out.println("Enter Y to confirm or N to go back to menu. ");
            String input = scan.nextLine();
            if(input.equals("N")){
                init();
                return;
            }
            if(input.equals("Y")){
                break;
            }
        }

        String salt = SecurityUtil.saltPassword();
        String hashedPassword = SecurityUtil.hashPassword(password,salt);

        User user = new User(username, hashedPassword, fullName, email, phoneNumber);
        data.add(user);
        mainUser = user;
        dbHelper.addUser(user, false, salt);  // Updated to include the salt
        System.out.println("User added!");
        init();
    }

    /**
     * Initiates the main menu for the application.
     * Depending on the login status, different menu options are presented to the user.
     * The user can choose to edit profile, view profile, access admin panel, logout or exit the application.
     * @throws SQLException if a database access error occurs.
     */
    public static void init() throws SQLException {
        displayUserType();

        if (mainUser == null) {
            MenuUtil.displayMenu("LOGIN", new String[] {
                    "Login",
                    "Register",
                    "Continue as guest",
                    "Exit"
            });
        } else {
            String[] options = {
                    "Edit profile",
                    "View profile",
                    "View scroll(s)"
            };
            if (mainUser instanceof Admin) {
                options = Arrays.copyOf(options, options.length + 1);
                options[options.length - 1] = "Admin Panel";
            }
            MenuUtil.displayMenu("MAIN MENU", options);
        }

        System.out.print("Please type a number: ");
        String input = scan.nextLine().trim();

        if (mainUser == null) {
            handleNonLoggedInInput(input);
        } else {
            handleLoggedInInput(input);
        }
    }

    /**
     * Handles user input for non-logged in users.
     * Non-logged in users have the options to login, start registration, perform guest login or exit.
     * @param input The user's menu selection as a string.
     * @throws SQLException if a database access error occurs.
     */
    public static void handleNonLoggedInInput(String input) throws SQLException {
        switch (input) {
            case "1":
                login();
                break;
            case "2":
                startRegistration();
                break;
            case "3":
                performGuestLogin();
                break;
            case "0":
                System.out.println("Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice. Please select again.");
                init();
                break;
        }
    }

    /**
     * Handles user input for logged-in users.
     * Logged-in users have the options to edit profile, view profile, logout or exit.
     * Additionally, if the logged-in user is an admin, they have the option to access the admin panel.
     * @param input The user's menu selection as a string.
     * @throws SQLException if a database access error occurs.
     */
    public static void handleLoggedInInput(String input) throws SQLException {
        switch (input) {
            case "1":
                editProfile(mainUser);
                break;
            case "2":
                viewProfile();
                break;
            case "3":
                scrollMenu.displayScrollMenu();
                break;
            case "4":
                if (mainUser instanceof Admin) {
                    adminPanel((Admin) mainUser);
                } else {
                    System.out.println("Invalid choice. Please select again.");
                    init();
                }
                break;
            case "0":
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please select again.");
                init();
                break;
        }
    }

    /**
     * Provides an administrative panel interface for Admin users to manage user accounts.
     * Admins can view all users, add new users, and delete existing users.
     * The method continues to display the admin panel and prompt for actions until the admin chooses to exit.
     *
     * @param mainUser The Admin user currently logged in and performing administrative actions.
     * @throws SQLException If a database access error occurs while performing user management actions.
     */
    public static void adminPanel(Admin mainUser) throws SQLException {
        DatabaseHelper dbHelper;
        try {
            dbHelper = new DatabaseHelper();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database helper: " + e.getMessage());
            return;
        }

        Scanner scan = new Scanner(System.in);

        while (true) {
            MenuUtil.displayMenu("Admin Panel", new String[]{
                    "View All Users",
                    "Add New User",
                    "Delete User",
                    "View Download Statistics",
                    "View Upload Statistics",
                    "Exit Admin Panel"
            });
            String input = scan.nextLine().trim();

            switch (input) {
                case "1":
                    mainUser.viewAllUsers();
                    break;
                case "2":
                    System.out.print("Enter username: ");
                    String username = scan.nextLine().trim();
                    System.out.print("Enter password: ");
                    String password = enterPassword();
                    System.out.print("Enter full name: ");
                    String fullName = scan.nextLine().trim();
                    System.out.print("Enter email address: ");
                    String email = scan.nextLine().trim();
                    System.out.print("Enter phone number: ");
                    int phoneNumber = Integer.parseInt(scan.nextLine().trim());
                    mainUser.addUser(username, password, fullName, email, phoneNumber);
                    break;
                case "3":
                    System.out.print("Enter the username of the user to delete: ");
                    String deleteUsername = scan.nextLine().trim();
                    mainUser.deleteUser(deleteUsername);
                    break;
                case "4":
                    mainUser.viewDownloadStatistics();
                    break;
                case "5":
                    mainUser.viewUploadStatistics();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice. Please select again.");
            }
        }
    }

    public static void displayUserType() {
        if (mainUser instanceof GuestUser) {
            System.out.println("User Type: Guest");
        } else if (mainUser != null) {
            System.out.println("Logged in as " + mainUser.getFullName());
        } else {
            System.out.println("User Type: Guest");
        }
    }

    public static void performGuestLogin() throws SQLException {
        // Create a guest user
        mainUser = new GuestUser();
        System.out.println("You are now logged in as a guest user.");
        guestMenu();
    }

    public static void guestMenu() throws SQLException {
        MenuUtil.displayMenu("Guest Menu", new String[]{
                "Browse scrolls",
                "View a scroll",
                "Add a simple scroll",
                "Exit Guest Mode"
        });
        String input = scan.nextLine().trim();
        switch (input) {
            case "1":
                scrollMenu.displayAllScrolls();
                guestMenu();
                break;
            case "2":
                scrollMenu.previewScroll();
                guestMenu();
                break;
            case "3":
                ScrollMgmt.addSimpleScroll();
                guestMenu();
                break;
            case "0":
                mainUser = null;
                System.out.println("You have exited guest mode.");
                init();
                break;
            default:
                System.out.println("Invalid choice. Please select again.");
        }
    }

    public static void viewProfile() {
        String profileInfo = "Full Name: " + mainUser.getFullName() + '\n' +
                "Username: " + mainUser.getUsername() + '\n' +
                "Phone Number: " + mainUser.getPhoneNumber() + '\n' +
                "Email Address: " + mainUser.getEmailAddress();
        String title = "User Profile";
        MenuUtil.displayContent(title, profileInfo);
    }

    public static void editProfile(User user) throws SQLException {
        MenuUtil.displayMenu("Edit Profile", new String[]{
                "Full Name",
                "Username",
                "Phone Number",
                "Email Address",
                "Password"
        });
        String input = scan.nextLine().trim();

        switch (input) {
            case "1": {
                String newFullName = enterFullName();
                user.setFullName(newFullName);
                break;
            }
            case "2": {
                String newUsername = enterUsername();
                user.setUsername(newUsername);
                break;
            }
            case "3": {
                int newPhoneNumber = enterPhoneNumber();
                user.setPhoneNumber(newPhoneNumber);
                break;
            }
            case "4": {
                String newEmailAddress = enterEmailAddress();
                user.setEmailAddress(newEmailAddress);
                break;
            }
            case "5": {
                while (true) {
                    System.out.println("please enter your old password:");
                    String oldPassword = enterPassword();
                    if (oldPassword.isEmpty()) {
                        break;
                    }
                    String salt = dbHelper.getSalt(user.getUsername());
                    if (salt == null) {
                        System.err.println("Error: Could not retrieve the salt for the user.");
                        return;
                    }
                    String hashedOldPassword = SecurityUtil.hashPassword(oldPassword, salt);
                    if (hashedOldPassword.equals(user.getPassword())) {
                        String newPassword = enterPassword();
                        if (newPassword.isEmpty()) {
                            break;
                        }
                        String hashedNewPassword = SecurityUtil.hashPassword(newPassword, salt);
                        dbHelper.updatePassword(user.getUsername(), hashedNewPassword);
                        user.setPassword(hashedNewPassword);
                        System.out.println("Your password has been successfully updated.");
                        break;
                    } else {
                        System.out.println("Wrong password! Try again.");
                    }
                }
                break;
            }

            default:
                System.out.println("Invalid input. Please try again.");
                break;
        }
    }

    /**
     * Handles the user login process. It prompts the user to enter their username and password.
     * If the login is successful, it sets the 'loggedIn' flag to true, indicating a successful login.
     * The user can also go back to the initial menu at any time by typing "BACK."
     * This method includes username and password validation and provides feedback to the user.
     */
    public static void login() throws SQLException {
        Connection connection = dbHelper.getConnection();
        String tableName = "users";

        do {
            System.out.println("\nPlease enter your username here: ");
            String usernameCheck = scan.nextLine();
            if (usernameCheck.equals("BACK")) {
                init();
                return;
            }
            ArrayList<String> ls = new ArrayList<>();
            for (User u : data) {
                ls.add(u.getUsername());
            }
            if (!ls.contains(usernameCheck)) {
                System.out.println("User does not exist! Try again.");
            } else {
                while (true) {
                    System.out.println("Please enter your password here:");
                    String passwordCheck = enterPassword();
                    if (passwordCheck.equals("BACK")) {
                        break;
                    }
                    for (User u : data) {
                        if (u.getUsername().equals(usernameCheck)) {
                            boolean isValidLogin = SecurityUtil.validateLogin(connection, tableName, usernameCheck, passwordCheck);
                            if (isValidLogin) {
                                System.out.println("\nSuccessfully logged in!\n");
                                mainUser = u;
                                mainUser.setLoggedIn(true);
                                break;
                            } else {
                                System.out.println("\nWrong password! Try again.\n");
                            }
                        }
                    }
                    if (mainUser != null) {
                        if (mainUser.isLoggedIn()) {
                            break;
                        }
                    }
                }
            }
        } while (!mainUser.isLoggedIn());

        init();
    }

    /**
     * Logs the user out of their account by setting the 'loggedIn' flag to false.
     * This method also displays a log-out message to the user and returns them to the
     * initial menu for further actions, such as logging in or registering a new account.
     */
    public static void logout() throws SQLException {
        mainUser = null;  // Set mainUser to null to indicate no user is logged in
        System.out.println("\nYou have successfully logged out.\n");
        init();
    }

    public static String enterFullName() throws SQLException {
        String fullName;
        while(true){
            System.out.println("Please enter your full name (space in between names): ");
            fullName = scan.nextLine().trim();
            if (fullName.equalsIgnoreCase("BACK")) {
                init();
                return null;
            }
            if(!fullName.matches("[a-zA-Z ]+")){
                System.out.println("Invalid! No special characters ");
            }
            else {
                String[] names = fullName.split(" ");
                for (int i = 0; i < names.length; i++) {
                    names[i] = names[i].substring(0, 1).toUpperCase() + names[i].substring(1).toLowerCase();
                }
                fullName = String.join(" ", names);
                break;
            }
        }
        return fullName;
    }

    public static String enterUsername() throws SQLException {
        String username;
        while(true){
            boolean taken = false;
            System.out.println("Please enter a username: ");
            username = scan.nextLine().trim();
            if(username.equals("BACK")){
                init();
                return null;
            }
            for(User u: data){
                if(u.getFullName().equals(username)){
                    System.out.println("That username is already taken: Type EXIT to log in or try again. ");
                    taken = true;
                }
            }
            if(!taken){
                break;
            }

        }
        return username;
    }

    public static int enterPhoneNumber() throws SQLException {
        int phoneNumber;
        while(true){
            System.out.println("Please enter a phone number: ");
            String phonenumberstring = scan.nextLine();
            if(phonenumberstring.equals("BACK")){
                init();
                return 0;
            }
            if(phonenumberstring.length() != 10 || !phonenumberstring.matches("[0-9]+")){
                System.out.println("Invalid phone number!");
            }
            else {
                phoneNumber = Integer.parseInt(phonenumberstring);
                break;
            }
        }
        return phoneNumber;
    }

    public static String enterEmailAddress() throws SQLException {
        String emailAddress;
        while(true){
            System.out.println("Please enter an email address: ");
            emailAddress = scan.nextLine().trim();
            if(emailAddress.equals("BACK")){
                init();
                return null;
            }
            String regex = "^[A-Za-z0-9+_.-]+@(.+)$";
            if(!emailAddress.matches(regex)){
                System.out.println("Invalid email address!");
            } else {
                break;
            }
        }
        return emailAddress;
    }

    public static String enterPassword() {
        JPasswordField jpf = new JPasswordField();
        JOptionPane jop = new JOptionPane(jpf, JOptionPane.QUESTION_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = jop.createDialog("Enter your password:");
        dialog.setAlwaysOnTop(true);
        dialog.toFront();
        dialog.requestFocus();
        dialog.setVisible(true);
        int result = (Integer) jop.getValue();
        dialog.dispose();
        char[] password = null;
        if (result == JOptionPane.OK_OPTION) {
            password = jpf.getPassword();
        } else {
            System.out.println("Cancelled password entry");
            System.exit(1);
        }
        return new String(password);
    }

    public static void loadUserData() throws SQLException {
        data = (ArrayList<User>) dbHelper.getUsers();
//        // Debugging
//        for (User user : data) {
//            System.out.println("User Details:");
//            System.out.println("Username: " + user.getUsername());
//            System.out.println("Password: " + user.getPassword());
//            System.out.println("Full Name: " + user.getFullName());
//            System.out.println("Email Address: " + user.getEmailAddress());
//            System.out.println("Phone Number: " + user.getPhoneNumber());
//            System.out.println("------------------------------");
//        }
    }

    /**
     * The entry point of the program. Initializes user data and presents the initial menu for user interaction.
     *
     * @param args Command-line arguments (not used in this program).
     */
    public static void main(String[] args) throws SQLException {
        System.out.println("\nWELCOME TO SCROLLS");
        System.out.println("------------------");

        dbHelper = new DatabaseHelper();
        loadUserData();
        scrollMenu = new ScrollMenu(dbHelper, scan);

        while (true) {
            init();
        }
    }
}
