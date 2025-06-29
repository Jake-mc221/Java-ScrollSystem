package utility;

public class MenuUtil {
    public static void printHeader(String title) {
        String border = "+------------------------------------------------------------------------------+";
        int totalPaddingSize = 76 - title.length() - 4;  // Subtracting 4 for "|- " and " -|"
        int leftPaddingSize = totalPaddingSize / 2 + 1;
        int rightPaddingSize = totalPaddingSize / 2 + 1;

        // Adjust padding if the total padding is odd
        if (totalPaddingSize % 2 != 0) {
            rightPaddingSize += 1;  // Add the extra space to the right side
        }

        String paddedTitle = "|- " + String.format("%-" + leftPaddingSize + "s", "")
                + title
                + String.format("%" + rightPaddingSize + "s", "") + " -|";
        System.out.println(border);
        System.out.println(paddedTitle);
        System.out.println(border);
    }

    public static void printMenu(String[] options) {
        String border = "+-----+------------------------------------------------------------------------+";
        System.out.println(border);
        for (int i = 0; i < options.length; i++) {
            // If this is the last option, set the option number to 0, otherwise use i + 1
            String optionNumber = "|   " + (i == options.length - 1 ? 0 : i + 1) + " ";
            String optionText = "| " + options[i]
                    + String.format("%" + (71 - options[i].length()) + "s", "") + "|";
            System.out.println(optionNumber + optionText);
        }
        System.out.println(border);
    }

    public static void printContent(String content) {
        String border = "+------------------------------------------------------------------------------+";
        System.out.println(border);
        String[] lines = content.split("\n");
        for (String line : lines) {
            System.out.println("| " + line + String.format("%" + (76 - line.length()) + "s", "") + " |");
        }
        System.out.println(border);
    }

    public static void displayMenu(String title, String[] options) {
        printHeader(title);
        printMenu(options);
    }

    public static void displayContent(String title, String content) {
        printHeader(title);
        printContent(content);
    }
}
