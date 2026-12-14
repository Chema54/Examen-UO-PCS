/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistence.database;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertNotSame;
import static junit.framework.Assert.assertSame;
import static junit.framework.Assert.assertTrue;
import org.junit.After;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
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

    /**
    * Guarda la conexion para cada prueba.
    */
    private Connection connection;
    /**
    * Guarda el properties original para reiniciarlo despues de las pruebas.
    */
    private Properties originalProperties;

    /**
    * Inicializa el ambiente de pruebas despues de cada test.
    *
    * @throws NoSuchFieldException si el properties no pudo ser encontrado.
    * @throws IllegalAccessException si no se puede acceder al properties.
    */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException{
        Session.getInstance().startSession(UserRole.ALUMNO);
        Field field = DBConnector.class.getDeclaredField("properties");
        field.setAccessible(true);
        Properties properties = (Properties) field.get(DBConnector.getInstance());
        originalProperties = (Properties) properties.clone();
    }
    
    /**
    * Remplaza la configuracion de la base usada por el singleton.
    *
    * @param properties configuracion del properties para asignarse a ciertas pruebas.
    * @throws NoSuchFieldException si el properties no pudo ser encontrado.
    * @throws IllegalAccessException si no se puede acceder al properties.
    */
    private void setProperties(Properties properties) throws NoSuchFieldException, IllegalAccessException {
        Field field = DBConnector.class.getDeclaredField("properties");
        field.setAccessible(true);
        field.set(DBConnector.getInstance(), properties);
    }
    
    /**
    * Restaura la configuracion orignal de la base de datos y cierra la sesion
    * despues de cada prueba ejecutada
    *
    * @throws SQLException si ocurre un error tratando de carrar la conexion.
    * @throws NoSuchFieldException si el properties no pudo ser encontrado.
    * @throws IllegalAccessException isi no se puede acceder al properties.
    */
    @After
    public void cleanup() throws SQLException, NoSuchFieldException, IllegalAccessException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
        setProperties(originalProperties);
        Session.getInstance().closeSession();
    }

    /**
    * Verifica la implementacion del patron singleton en el DBConnector
    */
    @Test
    public void testSingletonInstance() {
        DBConnector instance1 = DBConnector.getInstance();
        DBConnector instance2 = DBConnector.getInstance();
        assertNotNull(instance1);
        assertSame(instance1, instance2);
    }

    /**
    * Verifica que la conexion pueda ser establecida de manera exitosa
    * usando la sesion actual
    *
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
    @Test
    public void testSuccessfulConnection() throws SQLException {
        connection = DBConnector.getInstance().getConnection();
        assertNotNull(connection);
        assertFalse(connection.isClosed());
        assertTrue(connection.isValid(5));
    }

    /**
    * Verifica que la conexion ejecute query's de manera exitosa
    * y recupera la informacion
    *
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
    @Test
    public void testDatabaseQuery() throws SQLException {
        connection = DBConnector.getInstance().getConnection();
        try (Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery("SELECT DATABASE(), CURRENT_USER(), VERSION()")
        ) {
            assertTrue(result.next());
            assertNotNull(result.getString(1));
            assertNotNull(result.getString(2));
            assertNotNull(result.getString(3));
        }
    }

    /**
    * Verifica que todos los roles configurados puedan establecer una conexion
    *
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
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

    
    /**
    * Verifica el cierre de la conexion de la base de datos despues de haber
    * invocado el metodo
    *
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
    @Test
    public void testConnectionClosedAfterUse() throws SQLException {
        connection = DBConnector.getInstance().getConnection();
        assertFalse(connection.isClosed());
        connection.close();
        assertTrue(connection.isClosed());
    }

    /**
    * Verifica que el singleton pueda establecer multiples conexiones independientes
    *
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
    @Test
    public void testMultipleConnections() throws SQLException {
        try (Connection conn1 = DBConnector.getInstance().getConnection();
             Connection conn2 = DBConnector.getInstance().getConnection()
        ) {
            assertNotNull(conn1);
            assertNotNull(conn2);
            assertNotSame(conn1, conn2);
            assertTrue(conn1.isValid(5));
            assertTrue(conn2.isValid(5));
        }
    }
    
    /**
    * Verifica que la conexion no pueda establecerse si no existe
    * una sesion de usuario activa
    *
    * @throws SQLException si el intento de conexion falla debido a la
    * ausencia de una sesion activa.
    */
    @Test(expected = SQLException.class)
    public void testConnectionWithoutSession() throws SQLException {
        Session.getInstance().closeSession();
        DBConnector.getInstance().getConnection();
    }
    
    /**
    * Verifica que la autenticacion no pueda establecerse si no existe
    * una sesion de usuario activa
    *
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
    @Test
    public void testAuthenticationConnection() throws SQLException {
        Session.getInstance().closeSession();
        try (Connection connection = DBConnector.getInstance().getAuthenticationConnection()
        ) {
            assertNotNull(connection);
            assertTrue(connection.isValid(2));
        }
    }
    
    /**
    * Verifica que la autenticacion use la configuracion de 
    * authentication database account.
    *
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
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
    
    /**
    * Verifica que se produzca una IllegalArgumentException cuando no existen
    * credenciales configuradas para el rol del usuario actual.
    *
    * @throws NoSuchFieldException si no se encuentra el properties.
    * @throws IllegalAccessException si no se puede acceder al properties.
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
    @Test(expected = IllegalArgumentException.class)
    public void testConnectionWithoutRoleConfiguration() throws NoSuchFieldException, IllegalAccessException, SQLException {
        Properties properties = new Properties();
        properties.setProperty("db.url","jdbc:mysql://localhost/sistema_tutorias");
        setProperties(properties);
        DBConnector.getInstance().getConnection();
    }
    
    /**
    * Verifica que se produzca una IllegalArgumentException cuando no se ha
    * configurado la URL de conexión con la base de datos.
    *
    * @throws NoSuchFieldException si no se encuentra el properties.
    * @throws IllegalAccessException si no se puede acceder al properties.
    * @throws SQLException si ocurre un error al acceder a la base de datos.
    */
    @Test(expected = IllegalArgumentException.class)
    public void testConnectionWithoutURL() throws NoSuchFieldException, IllegalAccessException, SQLException {
        Properties properties = new Properties();
        properties.setProperty("db.alumno.username", "app_alumno");
        properties.setProperty("db.alumno.password", "test");
        setProperties(properties);
        DBConnector.getInstance().getConnection();
    }
    
    /**
    * Verifica que se produzca una SQLException cuando no es posible
    * establecer una conexión con la base de datos.
    *
    * @throws NoSuchFieldException si no se encuentra el properties.
    * @throws IllegalAccessException si no se puede acceder al properties.
    */
    @Test
    public void testConnectionSQLException() throws NoSuchFieldException, IllegalAccessException {
        Properties properties = new Properties();
        properties.setProperty("db.url", "jdbc:mysql://127.0.0.1:1/sistema_tutorias?connectTimeout=1000");
        properties.setProperty("db.alumno.username", "app_alumno");
        properties.setProperty("db.alumno.password", "test");
        setProperties(properties);
        try {
            DBConnector.getInstance().getConnection();
            fail("Se esperaba una SQLException.");
        } catch (SQLException e) {
            assertNotNull(e.getMessage());
            assertNotNull(e.getSQLState());
        }
    }
}
