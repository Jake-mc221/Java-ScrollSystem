package utility;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.anyString;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class SecurityUtilTest {

    /** Length definition for testing long password scenarios. */
    private static final int LONG_PASSWORD_LENGTH = 5000;
    /** A predefined test password for testing purposes. */
    private final String testPassword = "testPassword123";
    /** A dynamically generated salt for testing purposes. */
    private String testSalt;
    /** The hashed version of the testPassword using the testSalt. */
    private String hashedPassword;
    /** Mocked database connection for testing purposes. */
    private Connection mockConnection;
    /** Mocked result set for testing purposes. */
    private ResultSet mockResultSet;

    /**
     * Setup before each test case.
     *
     * @throws SQLException if a database error occurs
     */
    @BeforeEach
    public void setUp() throws SQLException {
        testSalt = SecurityUtil.saltPassword();
        hashedPassword = SecurityUtil.hashPassword(testPassword, testSalt);

        mockConnection = mock(Connection.class, RETURNS_DEEP_STUBS);
        mockResultSet = mock(ResultSet.class);
        when(mockConnection.prepareStatement(anyString()).executeQuery()).thenReturn(mockResultSet);
    }

    /**
     * Cleanup resources after each test case.
     *
     * @throws SQLException if a database error occurs
     */
    @AfterEach
    public void cleanUp() throws SQLException {
        if (mockResultSet != null) {
            mockResultSet.close();
        }
        if (mockConnection != null) {
            mockConnection.close();
        }
    }

    /**
     * Tests that the utility class constructor is private and throws an exception.
     *
     * @throws NoSuchMethodException if the constructor doesn't exist
     */
    @Test
    public void testPrivateConstructor() throws NoSuchMethodException {
        Constructor<SecurityUtil> constructor = SecurityUtil.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        Exception thrownException = assertThrows(InvocationTargetException.class, constructor::newInstance);
        assertTrue(Modifier.isPrivate(constructor.getModifiers()),
                "Constructor is not private");
        assertTrue(thrownException.getCause() instanceof UnsupportedOperationException,
                "Expected UnsupportedOperationException to be thrown, but was: " + thrownException.getCause());
    }

    /**
     * Tests the salting functionality.
     */
    @Test
    public void testSaltPassword() {
        assertNotEquals(testSalt, SecurityUtil.saltPassword());
    }

    /**
     * Tests the behavior of the hashing function when provided a null salt.
     */
    @Test
    public void testNullSalt() {
        assertNull(SecurityUtil.hashPassword(testPassword, null));
    }

    /**
     * Tests the hashing functionality.
     */
    @Test
    public void testHashPassword() {
        assertNotEquals(testPassword, SecurityUtil.hashPassword(testPassword, testSalt));
    }

    /**
     * Validates the verification functionality of a valid password.
     */
    @Test
    public void testIsValidPassword() {
        assertTrue(SecurityUtil.isValidPassword(testPassword, testSalt, hashedPassword));
        assertFalse(SecurityUtil.isValidPassword("wrongPassword", testSalt, hashedPassword));
    }

    /**
     * Validates the verification functionality of an empty password.
     */
    @Test
    public void testEmptyPassword() {
        String emptyPassword = "";
        String emptyHashed = SecurityUtil.hashPassword(emptyPassword, testSalt);
        assertTrue(SecurityUtil.isValidPassword(emptyPassword, testSalt, emptyHashed));
    }

    /**
     * Validates the verification functionality of a null password.
     */
    @Test
    public void testNullPassword() {
        assertNull(SecurityUtil.hashPassword(null, testSalt));
        assertFalse(SecurityUtil.isValidPassword(null, testSalt, hashedPassword));
    }

    /**
     * Validates the verification functionality of a long password.
     */
    @Test
    public void testLongPassword() {
        String longPassword = new String(new char[LONG_PASSWORD_LENGTH]).replace("\0", "A"); // 5000 characters long
        String longHashed = SecurityUtil.hashPassword(longPassword, testSalt);
        assertTrue(SecurityUtil.isValidPassword(longPassword, testSalt, longHashed));
    }

    /**
     * Validates the verification functionality of a password containing special characters.
     */
    @Test
    public void testSpecialCharacterPassword() {
        String specialPassword = "p@ssw0rd!";
        String specialHashed = SecurityUtil.hashPassword(specialPassword, testSalt);
        assertTrue(SecurityUtil.isValidPassword(specialPassword, testSalt, specialHashed));
    }

    /**
     * Validates the verification functionality of a password containing non-ASCII characters.
     */
    @Test
    public void testNonAsciiPassword() {
        String nonAsciiPassword = "pässwørd";
        String nonAsciiHashed = SecurityUtil.hashPassword(nonAsciiPassword, testSalt);
        assertTrue(SecurityUtil.isValidPassword(nonAsciiPassword, testSalt, nonAsciiHashed));
    }

    /**
     * Tests the validation of a login attempt with correct credentials.
     */
    @Test
    public void testValidateLoginSuccess() throws SQLException {
        setupSuccessfulLoginMock();
        assertTrue(SecurityUtil.validateLogin(mockConnection, "users", "testUser", testPassword));
    }

    /**
     * Tests the validation of a login attempt with incorrect credentials.
     */
    @Test
    public void testValidateLoginFail() throws SQLException {
        setupSuccessfulLoginMock();
        assertFalse(SecurityUtil.validateLogin(mockConnection, "users", "testUser", "wrongPassword"));
    }

    /**
     * Tests the validation of a login attempt with a non-existent user.
     */
    @Test
    public void testValidateLoginNoUser() throws SQLException {
        when(mockResultSet.next()).thenReturn(false);
        assertFalse(SecurityUtil.validateLogin(mockConnection, "users", "nonexistentUser", testPassword));
    }

    /**
     * Tests the behavior when an SQL exception is thrown during login validation.
     */
    @Test
    public void testSQLException() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenThrow(SQLException.class);
        assertThrows(SQLException.class, ()
                -> SecurityUtil.validateLogin(mockConnection, "users", "testUser", testPassword));
    }

    /**
     * Helper method to set up mocks simulating a login scenario.
     *
     * @throws SQLException if a database error occurs during mock setup
     */
    private void setupSuccessfulLoginMock() throws SQLException {
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getString("password")).thenReturn(hashedPassword);
        when(mockResultSet.getString("salt")).thenReturn(testSalt);
    }
}
