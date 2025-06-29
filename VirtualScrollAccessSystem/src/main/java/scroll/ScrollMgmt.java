package scroll;

import database.DatabaseHelper;
import main.Main;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ScrollMgmt {

    private static final Logger logger = Logger.getLogger(ScrollMgmt.class.getName());
    private static final Scanner scan = new Scanner(System.in);

    public static void removeScroll() {
        System.out.println("Enter the Id of the scroll you want to remove: ");
        try {
            int scrollId = Integer.parseInt(scan.nextLine());

            try {
                DatabaseHelper dbHelper = new DatabaseHelper();
                dbHelper.removeScroll(scrollId);
                System.out.println("Scroll deleted");
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "error", e);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid scroll ID. Please enter a valid number.");
        }
    }

    public static ByteArrayOutputStream readFile(ByteArrayOutputStream b) {

        try {
            System.out.print("Enter the file name: ");
            String fileName = "BinaryFiles/"+scan.nextLine();


            File file = new File(fileName);
            Scanner fileScanner = new Scanner(file);

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();

                byte[] lineBytes = line.getBytes(StandardCharsets.UTF_8);
                b.write(lineBytes, 0, lineBytes.length);

            }

        } catch (FileNotFoundException e) {
            System.err.println("File not found!");
        }
        return b;

    }

    public static void addSimpleScroll() {
        System.out.println("Enter the name of the new scroll: ");
        String scrollName = scan.nextLine();

        String input = "";
        while (true) {
            System.out.println("Binary content ");
            System.out.println("1: Enter manually");
            System.out.println("2: Upload file");
             input = scan.nextLine();

            if (input.equals("1") || input.equals("2")) {
                break; // Exit the loop when the user enters 1 or 2
            } else {
                System.out.println("Invalid input. Please try again.");
            }
        }

        ByteArrayOutputStream binaryContent = new ByteArrayOutputStream();

        if (input.equals("1")) {
            System.out.println("Enter the content for the scroll as a binary file. Type 'end' to finish.");

            for (int i = 1; i <= 10; i++) {
                System.out.print("Line " + i + ": ");
                String line = scan.nextLine();

                if (line.equalsIgnoreCase("end")) {
                    break;
                }

                byte[] lineBytes = line.getBytes(StandardCharsets.UTF_8);
                binaryContent.write(lineBytes, 0, lineBytes.length);
            }
        } else {
            binaryContent = readFile(binaryContent);
        }


        Scroll Scroll = new Scroll(scrollName, binaryContent.toByteArray());

        try {
            DatabaseHelper dbHelper = new DatabaseHelper();
            dbHelper.addScroll(Scroll, Main.mainUser.getUserId());
            System.out.println("Scroll added successfully!");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "SQLException occurred while adding a short scroll to the database.", e);
        }
    }
}
