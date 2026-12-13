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
import project.common.enums.UserRole;


public class DBConnector {
    private String url;
    private String user;
    private String password;
    private Connection connection = null;
    
    private static DBConnector instance;
    private Properties properties;

    private DBConnector() {
        properties = new Properties();
        try (InputStream input = new FileInputStream("database/db.properties")) {
            properties.load(input);
            Class.forName(properties.getProperty("db.driver"));

        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(
                "Error al cargar la configuracion de la base de datos", e
            );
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
            throw new SQLException("No existe una sesión activa.");
        }
        UserRole userRole = session.getCurrentRole();
        String username = properties.getProperty("db." + userRole.toString().toLowerCase() + ".username");
        String password = properties.getProperty("db." + userRole.toString().toLowerCase() + ".password");
        String url = properties.getProperty("db.url");
        if (username == null || password == null) {
            throw new IllegalArgumentException("No existe configuracion para el rol: " 
                + userRole.toString().toLowerCase());
        }
        return DriverManager.getConnection(url, username, password);
    }
    
    public Connection getAuthenticationConnection() throws SQLException {
        String username = properties.getProperty("db.autenticacion.username");
        String password = properties.getProperty("db.autenticacion.password");
        String url = properties.getProperty("db.url");
        if (username == null || password == null) {
            throw new IllegalArgumentException("No existe configuracion para la autenticacion.");
        }
        return DriverManager.getConnection(url, username, password);
    }
}

