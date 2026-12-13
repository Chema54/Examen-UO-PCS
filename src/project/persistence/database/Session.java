/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project.persistence.database;

import project.common.enums.UserRole;

/**
 *
 * @author josem
 */
public class Session {

    private static Session instance;
    private UserRole currentRole;

    private Session() {
    }

    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }

        return instance;
    }

    public void startSession(UserRole role) {
        if (role == null) {throw new IllegalArgumentException(
            "El rol de usuario no puede ser null.");
        }
        this.currentRole = role;
    }

    public UserRole getCurrentRole() {
        return currentRole;
    }

    public boolean isActive() {
        return currentRole != null;
    }

    public void closeSession() {
        currentRole = null;
    }
}
