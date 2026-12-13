/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistence.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertNotSame;
import static junit.framework.Assert.assertSame;
import static junit.framework.Assert.assertTrue;
import org.junit.After;
import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Test;
import project.persistence.database.Session;
import project.common.enums.UserRole;
import project.persistence.database.DBConnector;

/**
 *
 * @author josem
 */
public class DBConnectorTest {

    private Connection connection;

    @Before
    public void setUp() {
        Session.getInstance().startSession(UserRole.ALUMNO);
    }
    
    @After
    public void cleanup() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
        
        Session.getInstance().closeSession();
    }

    @Test
    public void testSingletonInstance() {
        DBConnector instance1 = DBConnector.getInstance();
        DBConnector instance2 = DBConnector.getInstance();

        assertNotNull(instance1);
        assertSame(instance1, instance2);
    }

    @Test
    public void testSuccessfulConnection() throws SQLException {

        connection = DBConnector.getInstance().getConnection();

        assertNotNull(connection);
        assertFalse(connection.isClosed());
        assertTrue(connection.isValid(5));
    }

    @Test
    public void testDatabaseQuery() throws SQLException {

        connection = DBConnector.getInstance().getConnection();

        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT DATABASE(), CURRENT_USER(), VERSION()")) {

            assertTrue(result.next());

            assertNotNull(result.getString(1));
            assertNotNull(result.getString(2));
            assertNotNull(result.getString(3));
        }
    }

    @Test
    public void testAllDatabaseRoles() throws SQLException {

        for (UserRole userRole : UserRole.values()) {
            Session.getInstance().startSession(userRole);
            try (Connection conn = DBConnector.getInstance().getConnection()) {
                assertNotNull(conn);
                assertFalse(conn.isClosed());
                assertTrue(conn.isValid(5));
            }
        }
    }

    @Test
    public void testConnectionClosedAfterUse() throws SQLException {

        connection = DBConnector.getInstance().getConnection();
        assertFalse(connection.isClosed());
        connection.close();
        assertTrue(connection.isClosed());
    }

    @Test
    public void testMultipleConnections() throws SQLException {

        try (Connection conn1 = DBConnector.getInstance().getConnection();
             Connection conn2 = DBConnector.getInstance().getConnection()) {
            assertNotNull(conn1);
            assertNotNull(conn2);
            assertNotSame(conn1, conn2);
            assertTrue(conn1.isValid(5));
            assertTrue(conn2.isValid(5));
        }
    }
    
    @Test(expected = SQLException.class)
    public void testConnectionWithoutSession() throws SQLException {
        Session.getInstance().closeSession();

        DBConnector.getInstance().getConnection();
    }
    
    @Test
    public void testAuthenticationConnection() throws SQLException {
        Session.getInstance().closeSession();
        try (Connection connection = DBConnector.getInstance().getAuthenticationConnection()) {
            assertNotNull(connection);
            assertTrue(connection.isValid(2));
        }
    }
    
    @Test
    public void testAuthenticationConnectionUser() throws SQLException {
        Session.getInstance().closeSession();
        try (Connection connection = DBConnector.getInstance().getAuthenticationConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT CURRENT_USER(), DATABASE()")
        ) {
            assertTrue(resultSet.next());
            assertTrue(resultSet.getString("CURRENT_USER()").startsWith("app_autenticacion@"));
            assertEquals("sistema_tutorias",resultSet.getString("DATABASE()"));
        }
    }
}
