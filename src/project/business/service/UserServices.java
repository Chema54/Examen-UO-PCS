/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project.business.service;

/**
 *
 * @author josem
 */
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import project.common.enums.UserState;
import project.persistence.dao.UserDAO;
import project.persistence.dto.UserDTO;
import project.persistence.dto.UserViewDTO;
import project.persistence.interfaces.IUserDAO;

public class UserServices {

    private final IUserDAO userDao;

    public UserServices() {
        this.userDao = new UserDAO();
    }
    
    public UserServices(IUserDAO userDao) {
        this.userDao = userDao;
    }

    public UserServices(UserDAO userDAO) {
        this.userDao = userDAO;
    }

    public boolean registerUser(UserDTO userDto)throws SQLException, IOException {
        validateUserData(userDto);
        if (userDao.isNameRegistered(userDto.getUserName())) {
            throw new IllegalArgumentException("El nombre de usuario ya se encuentra registrado.");
        }
        return userDao.insertUser(userDto);
    }

    public boolean updateUserStatus(int userId, UserState userState) throws SQLException, IOException {
        if (userId <= 0) {
            throw new IllegalArgumentException("El identificador del usuario no es válido.");
        }
        if (userState == null) {
            throw new IllegalArgumentException("El estado del usuario es obligatorio.");
        }
        return userDao.updateUserStatus(userId, userState);
    }

    public UserDTO login(String username, String password) throws SQLException, IOException {
        validateCredentials(username, password);
        UserDTO userDto = userDao.getUserByUsernameAndPassword(username.trim(), password);
        if (userDto == null || userDto.getUserId() <= 0) {
            throw new IllegalArgumentException("El nombre de usuario o contraseña son incorrectos.");
        }
        if (userDto.getUserState() != UserState.ACTIVO) { 
            throw new IllegalArgumentException("El usuario se encuentra inactivo.");
        }
        return userDto;
    }

    public boolean isUsernameRegistered(String username) throws SQLException, IOException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        return userDao.isNameRegistered(username.trim());
    }

    private void validateUserData(UserDTO userDto) {
        if (userDto == null) {
            throw new IllegalArgumentException("Los datos del usuario son obligatorios.");
        }
        validateCredentials(userDto.getUserName(),userDto.getPassword());
        if (userDto.getUserRole() == null) {
            throw new IllegalArgumentException("El rol del usuario es obligatorio.");
        }
        if (userDto.getUserState() == null) {
            throw new IllegalArgumentException("El estado del usuario es obligatorio.");
        }
    }

    private void validateCredentials(String username, String password) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }
    }
    
    public List<UserViewDTO> getAllUsers() throws SQLException {
        return userDao.getAllUsers();
    }
}
