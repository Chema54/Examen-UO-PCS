/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project.persistence.dto;

import project.common.enums.UserRole;
import project.common.enums.UserState;

/**
 *
 * @author josem
 */
public class UserDTO {

    private int userId;
    private String userName;
    private String password;
    private UserRole userRole;
    private UserState userState;

    public UserDTO() {
    }

    public UserDTO(int userId, String userName,
                   String password, UserRole userRole,
                   UserState userState) {
        this.userId = userId;
        this.userName = userName;
        this.password = password;
        this.userRole = userRole;
        this.userState = userState;
    }

    private UserDTO(Builder builder) {
        this.userId = builder.userId;
        this.userName = builder.userName;
        this.password = builder.password;
        this.userRole = builder.userRole;
        this.userState = builder.userState;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }

    public UserState getUserState() {
        return userState;
    }

    public void setUserState(UserState userState) {
        this.userState = userState;
    }

    public static class Builder {
        private int userId;
        private String userName;
        private String password;
        private UserRole userRole;
        private UserState userState;

        public Builder userId(int userId) {
            this.userId = userId;
            return this;
        }

        public Builder userName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder userRole(UserRole userRole) {
            this.userRole = userRole;
            return this;
        }

        public Builder userState(UserState userState) {
            this.userState = userState;
            return this;
        }

        public UserDTO build() {
            return new UserDTO(this);
        }
    }
}
