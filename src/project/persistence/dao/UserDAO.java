/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project.persistence.dao;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import project.common.enums.UserRole;
import project.common.enums.UserState;
import project.persistence.database.DBConnector;
import project.persistence.dto.UserDTO;
import project.persistence.interfaces.IUserDAO;

/**
 *
 * @author josem
 */
// import org.mindrot.jbcrypt.BCrypt;

public class UserDAO implements IUserDAO{
    
    private static final String INSERT_USER =
        "INSERT INTO usuario (nombre_usuario, contrasena, rol, estado) "
        + "VALUES (?, ?, ?, ?)";

    private static final String UPDATE_USER_STATUS =
        "UPDATE usuario SET estado = ? WHERE id_usuario = ?";

    private static final String GET_USER_BY_NAME_AND_PASSWORD =
        "SELECT id_usuario, nombre_usuario, contrasena, rol, estado "
        + "FROM usuario WHERE nombre_usuario = ? AND contrasena = ?";

    @Override
    public boolean insertUser(UserDTO userDto)throws SQLException, IOException{
        try(Connection connection = DBConnector.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(INSERT_USER);
        ){
            statement.setString(1, userDto.getUserName());
            statement.setString(2, userDto.getPassword());
            statement.setString(3, userDto.getUserRole().name());
            statement.setString(4, userDto.getUserState().name());
            return statement.executeUpdate() > 0;
        }
    }
    
    @Override
    public boolean updateUserStatus(int userId, UserState userState) throws SQLException, IOException {
        try(Connection connection = DBConnector.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(UPDATE_USER_STATUS);
        ){
            statement.setString(1, userState.name());
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        }
    }
    
    @Override
    public UserDTO getUserByUsernameAndPassword(String username, String password) throws SQLException, IOException {
        try(Connection connection = DBConnector.getInstance().getAuthenticationConnection();
            PreparedStatement statement = connection.prepareStatement(GET_USER_BY_NAME_AND_PASSWORD);
        ){
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return UserDTO.builder().
                    userId(resultSet.getInt("id_usuario")).
                    userName(resultSet.getString("nombre_usuario")).
                    password(resultSet.getString("contrasena")).
                    userRole(UserRole.valueOf(resultSet.getString("rol"))).
                    userState(UserState.valueOf(resultSet.getString("estado"))).
                    build();
                }
            }
        }
        return null;
    }

    public boolean isNameRegistered(String username) throws SQLException, IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

}
