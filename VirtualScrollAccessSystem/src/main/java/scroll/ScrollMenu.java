package scroll;

import database.DatabaseHelper;
import main.Main;
import utility.MenuUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ScrollMenu {

    private static final Logger logger = Logger.getLogger(ScrollMenu.class.getName());
    private final DatabaseHelper dbHelper;
    private final Scanner scan;

    public ScrollMenu(DatabaseHelper dbHelper, Scanner scan) {
        this.dbHelper = dbHelper;
        this.scan = scan;
    }

    public DatabaseHelper getDbHelper(){return this.dbHelper;}

    public Scanner getScanner(){return this.scan;}

    public void displayScrollMenu() {
        while (true) {
            String[] options = {
                    "View all available scrolls",
                    "View a scroll",
                    "View a specific line of a scroll",
                    "Search for a specific scroll",
                    "Download a scroll",
                    "Upload a scroll",
                    "Remove a scroll",
                    "Edit a scroll",
                    "Return to main menu"
            };
            MenuUtil.displayMenu("Scroll Menu:", options);

            String choice = scan.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        displayAllScrolls();
                        break;
                    case "2":
                        //viewScroll();
                        break;
                    case "3":
                        viewSpecificLine();
                        break;
                    case "4":
                        //searchScroll();
                        break;
                    case "5":
                        downloadScroll();
                        break;
                    case "6":
                        ScrollMgmt.addSimpleScroll();
                        break;
                    case "7":
                        ScrollMgmt.removeScroll();
                        break;
                    case "8":
                        //
                        break;
                    case "0":
                        Main.init();
                        break;
                    default:
                        System.out.println("Invalid choice. Please select again.");
                }
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "SQLException occurred while processing your request.", e);
            } catch (Exception e) {
                logger.log(Level.SEVERE, "An unexpected error occurred while processing your request.", e);
            }
        }
    }

    public void displayAllScrolls() {
        try {
            List<Scroll> allScrolls = dbHelper.getScrolls();
            if (allScrolls.isEmpty()) {
                MenuUtil.displayContent("Available Scrolls", "No scrolls available.");
                return;
            }

            StringBuilder content = new StringBuilder();
            for (Scroll scroll : allScrolls) {
                String formattedScrollDetail = String.format("   %d | %s \n", scroll.getScrollID(), scroll.getScrollName());
                content.append(formattedScrollDetail);
            }
            MenuUtil.displayContent("Available Scrolls", content.toString());
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "SQLException occurred while retrieving scrolls from the database.", e);
        }
    }

    public void viewSpecificLine() {
        try {
            System.out.println("Enter the ID of the scroll:");
            int scrollID = Integer.parseInt(scan.nextLine());

            Scroll selectedScroll = null;
            List<Scroll> allScrolls = dbHelper.getScrolls();
            for (Scroll scroll : allScrolls) {
                if (scroll.getScrollID() == scrollID) {
                    selectedScroll = scroll;
                    break;
                }
            }

            if (selectedScroll == null) {
                MenuUtil.displayContent("Specific Line View", "Scroll with ID " + scrollID + " not found.");
                return;
            }

            System.out.println("Enter the line number you wish to view:");
            int lineNumber;
            try {
                lineNumber = Integer.parseInt(scan.nextLine().trim());
            } catch (NumberFormatException e) {
                MenuUtil.displayContent("Specific Line View", "Invalid line number.");
                return;
            }

            String content = new String(selectedScroll.getBinaryFile());
            String[] lines = content.split("\n");
            if (lineNumber > 0 && lineNumber <= lines.length) {
                String lineTitle = "Line " + lineNumber;
                String lineContent = lines[lineNumber - 1];
                MenuUtil.displayContent(lineTitle, lineContent);
            } else {
                MenuUtil.displayContent("Specific Line View", "Invalid line number.");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "SQLException occurred while retrieving a specific scroll line from the database.", e);
        }
    }

    public void previewScroll() {
        try {
            System.out.println("Enter the ID of the scroll you wish to preview:");
            int scrollID = Integer.parseInt(scan.nextLine());

            Scroll selectedScroll = null;
            List<Scroll> allScrolls = dbHelper.getScrolls();
            for (Scroll scroll : allScrolls) {
                if (scroll.getScrollID() == scrollID) {
                    selectedScroll = scroll;
                    break;
                }
            }

            if (selectedScroll == null) {
                MenuUtil.displayContent("Scroll Preview", "Scroll with ID " + scrollID + " not found.");
                return;
            }

            String content = new String(selectedScroll.getBinaryFile());
            String[] lines = content.split("\n");
            int previewLines = Math.min(5, lines.length);

            StringBuilder previewContent = new StringBuilder();
            for (int i = 0; i < previewLines; i++) {
                previewContent.append(lines[i]).append("\n");
            }
            previewContent.append(" ... \n");

            MenuUtil.displayContent("Scroll Preview", previewContent.toString());
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "SQLException occurred while previewing a scroll from the database.", e);
        }
    }

    public void downloadScroll() {
        try {
            System.out.println("Enter the ID of the scroll you wish to download:");
            String scrollIdInput = scan.nextLine();
            int scrollId;
            try {
                scrollId = Integer.parseInt(scrollIdInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Scroll ID must be a numeric value.");
                return;
            }

            Scroll selectedScroll = null;
            List<Scroll> allScrolls = dbHelper.getScrolls();
            for (Scroll scroll : allScrolls) {
                if (scroll.getScrollID() == scrollId) {
                    selectedScroll = scroll;
                    break;
                }
            }

            if (selectedScroll == null) {
                System.out.println("No scroll found with ID " + scrollId + ".");
                return;
            }

            dbHelper.incrementDownloadCount(scrollId);

            // Ensure the scrollDownloads directory exists
            File downloadsDir = new File("scrollDownloads");
            if (!downloadsDir.exists()) {
                boolean dirCreated = downloadsDir.mkdir();
                if (!dirCreated) {
                    System.out.println("Unable to create downloads directory. Please check your file system permissions.");
                    return;
                }
            }

            // Determine the file name and path
            String fileName = selectedScroll.getScrollName() + ".bin";  // Assuming binary files have a .bin extension
            File file = new File(downloadsDir, fileName);

            // Write the binary data to the file
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(selectedScroll.getBinaryFile());
            }

            System.out.println("Download complete: " + file.getAbsolutePath());

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "An SQL exception occurred while attempting to download a scroll from the database.", e);
        } catch (IOException e) {
            System.out.println("An error occurred while writing to file.");
        }
    }
}
