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
public class UserViewDTO {

    private String personName;
    private String userName;
    private UserRole userRole;
    private UserState userState;

    public UserViewDTO() {
    }

    public UserViewDTO(String personName, String userName,
                       UserRole userRole, UserState userState) {
        this.personName = personName;
        this.userName = userName;
        this.userRole = userRole;
        this.userState = userState;
    }

    private UserViewDTO(Builder builder) {
        this.personName = builder.personName;
        this.userName = builder.userName;
        this.userRole = builder.userRole;
        this.userState = builder.userState;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getPersonName() {
        return personName;
    }

    public void setPersonName(String personName) {
        this.personName = personName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

        private String personName;
        private String userName;
        private UserRole userRole;
        private UserState userState;

        public Builder personName(String personName) {
            this.personName = personName;
            return this;
        }

        public Builder userName(String userName) {
            this.userName = userName;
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

        public UserViewDTO build() {
            return new UserViewDTO(this);
        }
    }
}

