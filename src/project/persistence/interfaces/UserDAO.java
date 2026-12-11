/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package project.persistence.interfaces;

import java.io.IOException;
import java.sql.SQLException;
import project.persistence.dto.UserDTO;

/**
 *
 * @author josem
 */
public interface UserDAO {
    UserDTO getUserByUsernameAndPassword(String username, String password) throws SQLException, IOException;
    
}
