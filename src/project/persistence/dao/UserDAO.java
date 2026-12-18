/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project.persistence.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import project.common.enums.UserRole;
import project.common.enums.UserState;
import project.common.util.SystemLogger;
import project.persistence.database.DBConnector;
import project.persistence.dto.UserDTO;
import project.persistence.dto.UserViewDTO;
import project.persistence.interfaces.IUserDAO;

/**
 *
 * @author josem
 */
// import org.mindrot.jbcrypt.BCrypt;

public class UserDAO implements IUserDAO{
    
    private static final Logger LOGGER = SystemLogger.getLogger(UserDAO.class);
    
    private static final String INSERT_USER =
        "INSERT INTO usuario (nombre_usuario, contrasena, rol, estado) "
        + "VALUES (?, ?, ?, ?)";

    private static final String UPDATE_USER_STATUS =
        "UPDATE usuario SET estado = ? WHERE id_usuario = ?";

    private static final String GET_USER_BY_NAME_AND_PASSWORD =
        "SELECT id_usuario, nombre_usuario, contrasena, rol, estado "
        + "FROM usuario WHERE nombre_usuario = ? AND contrasena = ?";
    
    private static final String IS_NAME_REGISTERED =
    "SELECT EXISTS (SELECT 1 FROM usuario WHERE nombre_usuario = ?)";
    
    /**
     * Consulta para la vista de los usuarios, del menu de administrador
     */
    private static final String GET_ALL_USERS_VIEWS =
    "SELECT * FROM vista_usuarios ORDER BY nombre_persona ASC";
    
    

    /**
     * Inserta un nuevo usuario en la base de datos.
     *
     * @param userDto que contiene los datos del usuario
     * @return true si el usuario logra insertarse, sino es falso.
     * @throws SQLException si ocurre un error con la base de datos.
     */
    @Override
    public boolean insertUser(UserDTO userDto)throws SQLException {
        try (Connection connection = DBConnector.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(INSERT_USER);
        ){
            statement.setString(1, userDto.getUserName());
            statement.setString(2, userDto.getPassword());
            statement.setString(3, userDto.getUserRole().name());
            statement.setString(4, userDto.getUserState().name());
            return statement.executeUpdate() > 0;
        } catch (SQLException sqlex) {
            LOGGER.log(Level.SEVERE, "Error SQL al insertar un usuario.", sqlex);
            throw sqlex;
        } 
    }
    
    /**
     * Actualia el estado del usuario para inactivarlo.
     *
     * @param userId como identificador del usuario
     * @param userState como el estado actual del usuario
     * @return true si el usuario logra actualizar el usuario, falso si no lo consigue.
     * @throws SQLException si ocurre un error con la base de datos.
     */
    @Override
    public boolean updateUserStatus(int userId, UserState userState) throws SQLException {
        try (Connection connection = DBConnector.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(UPDATE_USER_STATUS);
        ) {
            statement.setString(1, userState.name());
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException sqlex) {
            LOGGER.log(Level.SEVERE, "Error SQL al actualizar el estado del usuario.", sqlex);
            throw sqlex;
        }
    }
    
    /**
     * Obtiene el usuario con las credenciales.
     *
     * @param username como el nombre del usuario
     * @param password como contraseña encryptada del usuario
     * @return true si el usuario logra obtener la informacion del usuario, falso si no lo consigue.
     * @throws SQLException si ocurre un error con la base de datos.
     */
    @Override
    public UserDTO getUserByUsernameAndPassword(String username, String password) throws SQLException {
        try (Connection connection = DBConnector.getInstance().getAuthenticationConnection();
            PreparedStatement statement = connection.prepareStatement(GET_USER_BY_NAME_AND_PASSWORD);
        ) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return UserDTO.builder()
                    .userId(resultSet.getInt("id_usuario"))
                    .userName(resultSet.getString("nombre_usuario"))
                    .password(resultSet.getString("contrasena"))
                    .userRole(UserRole.valueOf(resultSet.getString("rol")))
                    .userState(UserState.valueOf(resultSet.getString("estado")))
                    .build();
                }
            }
        } catch (SQLException sqlex) {
            LOGGER.log(Level.SEVERE, "Error SQL al consultar un usuario.", sqlex);
            throw sqlex;
        }
        return null;
    }

    /**
     * Obtiene el usuario con el nombre del usuario.
     *
     * @param username como el nombre del usuario
     * @return true si el usuario logra obtener la informacion del usuario, falso si no lo consigue.
     * @throws SQLException si ocurre un error con la base de datos.
     */
    @Override
    public boolean isNameRegistered(String username) throws SQLException {
        try (Connection connection = DBConnector.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(IS_NAME_REGISTERED);
        ) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    boolean registered = resultSet.getBoolean(1);
                    LOGGER.fine("Consulta de disponibilidad del nombre de usuario finalizada.");
                    return registered;
                }
            }
            return false;
        } catch (SQLException sqlex) {
            LOGGER.log(Level.SEVERE, "Error SQL al verificar el nombre de usuario.", sqlex);
            throw sqlex;
        }
    }
    
    /**
     * Obtiene lista de Usuarios registrada en el sistema.
     *
     * @return lista de Usuarios y los nombres de cada Alumno y Tutor.
     * @throws SQLException si ocurre un error con la base de datos.
     */
    @Override
    public List<UserViewDTO> getAllUsers() throws SQLException {
        List<UserViewDTO> users = new ArrayList<>();
        try (Connection connection = DBConnector.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_ALL_USERS_VIEWS);
             ResultSet resultSet = statement.executeQuery();
        ) {
            while (resultSet.next()) {
                UserViewDTO userViewDto = UserViewDTO.builder()
                .personName(resultSet.getString("nombre_persona"))
                .userRole(UserRole.valueOf(resultSet.getString("rol")))
                .userName(resultSet.getString("nombre_usuario"))
                .userState(UserState.valueOf(resultSet.getString("estado")))
                .build();      
                users.add(userViewDto);
            }
        }
        return users;
    }

}
