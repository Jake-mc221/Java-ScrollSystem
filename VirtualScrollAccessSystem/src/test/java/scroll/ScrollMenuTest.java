package scroll;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import database.DatabaseHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import utility.SecurityUtil;

import javax.swing.*;
import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public final class ScrollMenuTest {

    private Connection mockConnection;
    private DatabaseHelper dbHelperTest;
    private Scanner scanTest;
    private ScrollMenu scrollMenuTest;
    private int testUploaderId;

    /**
     * Setup before each test case.
     *
     * @throws SQLException if a database error occurs
     */
    @BeforeEach
    public void setUp() {

        dbHelperTest = mock(DatabaseHelper.class);
        scanTest = new Scanner(System.in);
        scrollMenuTest = new ScrollMenu(dbHelperTest, scanTest);
        testUploaderId = 0;
    }


    // comment this out if you want to view the file
//    @AfterEach
//    public void tearDown() {
//        // Clean up the temporary directory
//        // This is just an example; adapt it to your actual test environment
//        File downloadFile = new File("download.txt");
//        if (downloadFile.exists()) {
//            downloadFile.delete();
//        }
//    }


    /**
     * Tests the constructor and if its working properly
     *
     * @throws SQLException
     */
    @Test
    public void testConstructor() {
        assertEquals(scrollMenuTest.getDbHelper(), dbHelperTest);
        assertEquals(scrollMenuTest.getScanner(), scanTest);
    }

    @Test
    public void testDownload() throws SQLException {

        int scrollId = 1;
        byte[] binaryFile = new byte[] { 0x75, 0x75, 0x75, 0x75, 0x75 };
        Scroll testScroll = new Scroll("tester",binaryFile);
        testScroll.setScrollID(scrollId);
        dbHelperTest.addScroll(testScroll, testUploaderId);

        String simulatedInput = "1\n";

        InputStream inputStream = new ByteArrayInputStream(simulatedInput.getBytes());
        Scanner scanner = new Scanner(inputStream);

        ScrollMenu scrollMenuTestDownload = new ScrollMenu(dbHelperTest, scanner);


        when(dbHelperTest.getScrolls()).thenReturn(List.of(testScroll));
        doNothing().when(dbHelperTest).incrementDownloadCount(scrollId);

        // Execute the downloadScroll method
        scrollMenuTestDownload.downloadScroll();

        // Check the contents of the download.txt file
        String expectedContent = "0111010101110101011101010111010101110101\n";

        try {
            File downloadFile = new File("download.txt");
            assertTrue(downloadFile.exists());

            System.out.println(downloadFile.getAbsolutePath());
            String path = downloadFile.toString();
            String binaryData = Files.readString(Path.of(path));

            assertEquals(expectedContent, binaryData);
        } catch (IOException e) {
            fail("Error reading the download.txt file: " + e.getMessage());
        }



    }
    
}