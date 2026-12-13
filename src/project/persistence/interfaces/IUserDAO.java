/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package project.persistence.interfaces;

import java.io.IOException;
import java.sql.SQLException;
import project.common.enums.UserState;
import project.persistence.dto.UserDTO;

/**
 *
 * @author josem
 */
public interface IUserDAO{
        
    boolean insertUser(UserDTO userDto) throws SQLException, IOException;
    
    boolean updateUserStatus(int userId, UserState userState) throws SQLException, IOException;

    UserDTO getUserByUsernameAndPassword(String username, String password) throws SQLException, IOException;
    
    boolean isNameRegistered(String username) throws SQLException, IOException;
    
    
    
}
