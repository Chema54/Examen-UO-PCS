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

/**
 *
 * @author josem
 */
// import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {
    
    private static final String GET_USER_BY_NAME_AND_PASSWORD = "Consulta x";

    public UserDTO getUserByUsernameAndPassword(String username, String password) throws SQLException, IOException {
        UserDTO userDto = new UserDTO();
        try(Connection connection = DBConnector.getInstance().getConnection(username);
            PreparedStatement statement = connection.prepareStatement(GET_USER_BY_NAME_AND_PASSWORD);
        ){
            try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                userDto = UserDTO.builder()
                    .userId(resultSet.getInt("id_usuario"))
                    .userName(resultSet.getString("nombre_usuario"))
                    .password(resultSet.getString("contraseña"))
                    .userRole(UserRole.valueOf(resultSet.getString("rol")))
                    .userState(UserState.valueOf(resultSet.getString("estado")))
                    .build();
                }
            }
        }
        return userDto;
    }
}
