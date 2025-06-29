package db;

import database.DatabaseHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import user.User;
import scroll.Scroll;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class DatabaseHelperTest {
    DatabaseHelper db;

    @BeforeEach
    public void setUp() throws SQLException {
        db = new DatabaseHelper();
        db.switchDatabase("testDatabase.db");
    }

    @AfterEach
    public void restore() throws SQLException {
        db.deleteScrollTable();
        db.deleteUsersTable();
        db.deleteScrollDownloadsTable();
        db.deleteScrollUploadsTable();
    }

    @Test
    public void testAddUser() throws SQLException {
        assertDoesNotThrow( () -> db.addUser(new User("j","j","j","j",020002), false, "ff"));
        assertEquals(1, db.getUsers().size());
    }

    @Test
    public void testAddScroll() throws SQLException {
        byte[] myvar = "aaa".getBytes();

        assertDoesNotThrow( () -> db.addScroll(new Scroll("s", myvar), 1));
        assertEquals(1, db.getScrolls().size());
    }

    @Test
    public void testRemoveScroll() throws SQLException {
        byte[] myvar = "aaa".getBytes();

        assertDoesNotThrow( () -> db.addScroll(new Scroll("s", myvar), 1));
        assertEquals(1, db.getScrolls().size());

        db.removeScroll(1);
        assertEquals(0, db.getScrolls().size());

    }

    @Test
    public void testRemoveUser() throws SQLException {
        assertDoesNotThrow( () -> db.addUser(new User("j","j","j","j",020002), false, "ff"));
        assertEquals(1, db.getUsers().size());

        db.removeUser("j");
        assertEquals(0, db.getUsers().size());

    }

    @Test
    public void testGetScrolls() throws SQLException {
        byte[] myvar = "aaa".getBytes();

        assertDoesNotThrow( () -> db.addScroll(new Scroll("s", myvar), 1));
        assertDoesNotThrow( () -> db.addScroll(new Scroll("s", myvar), 2));
        assertDoesNotThrow( () -> db.addScroll(new Scroll("s", myvar), 3));
        assertEquals(3, db.getScrolls().size());

    }

    @Test
    public void testGetUsers() throws SQLException {
        assertDoesNotThrow( () -> db.addUser(new User("j","j","j","j",020002), false, "ff"));
        assertDoesNotThrow( () -> db.addUser(new User("a","j","j","j",020002), false, "ff"));

        assertEquals(2, db.getUsers().size());
    }

    @Test
    public void testGetSalt() {
        assertDoesNotThrow( () -> db.addUser(new User("a","j","j","j",020002), false, "ff"));
        assertEquals("ff", db.getSalt("j"));
    }



}
