package com.team26.project.dto;

import com.team26.project.enums.UserRoles;

public class UserDTO {

    private String username;

    private String email;

    private UserRoles role;

    public UserDTO() { // no-arg constructor
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }




}
