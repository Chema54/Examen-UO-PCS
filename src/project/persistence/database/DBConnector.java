/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package project.persistence.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import project.common.enums.UserRole;
import project.common.util.SystemLogger;


public class DBConnector {

    private static final Logger LOGGER =SystemLogger.getLogger(DBConnector.class);
    
    private static DBConnector instance;
    private Properties properties;

    private DBConnector() {
        properties = new Properties();
        try (InputStream input = new FileInputStream("database/db.properties")) {
            properties.load(input);
            Class.forName(properties.getProperty("db.driver"));
        } catch (IOException ioex){
            LOGGER.log(Level.SEVERE,"Error al leer el archivo de configuracion de la base de datos.", ioex);
            throw new RuntimeException("No fue posible leer la configuración de la base de datos.", ioex);
        } catch (ClassNotFoundException cnfex){
            LOGGER.log(Level.SEVERE, "No se encontro el controlador JDBC de MySQL.", cnfex);
            throw new RuntimeException("No fue posible cargar el controlador de la base de datos.", cnfex);
        }
    }

    public static DBConnector getInstance() {
        if (instance == null) {
            instance = new DBConnector();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        Session session = Session.getInstance();
        if (!session.isActive()) {
            LOGGER.warning("Se intento establecer una conexión sin una sesion activa.");
            throw new SQLException("No existe una sesion activa.");
        }
        UserRole userRole = session.getCurrentRole();
        String role = userRole.toString().toLowerCase();
        String username = properties.getProperty("db." + userRole.toString().toLowerCase() + ".username");
        String password = properties.getProperty("db." + userRole.toString().toLowerCase() + ".password");
        String url = properties.getProperty("db.url");
        if (username == null || password == null || url == null) {
            LOGGER.severe("Configuracion de conexion inexistente para el rol: " + role);
            throw new IllegalArgumentException("No existe configuracion para el rol: " + role);
        }
        return DriverManager.getConnection(url, username, password);
    }
    
    public Connection getAuthenticationConnection() throws SQLException {
        String username = properties.getProperty("db.autenticacion.username");
        String password = properties.getProperty("db.autenticacion.password");
        String url = properties.getProperty("db.url");
        if (username == null || password == null) {
            LOGGER.severe("Configuración de conexión para autenticación inexistente.");
            throw new IllegalArgumentException("No existe configuracion para la autenticacion.");
        }
        try{
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException sqlex){
            LOGGER.log(Level.SEVERE,"Error al establecer la conexion con MySQL. SQLState: " 
                + sqlex.getSQLState()+ ", ErrorCode: " + sqlex.getErrorCode(),sqlex);
            throw sqlex;
        }
    }
}

