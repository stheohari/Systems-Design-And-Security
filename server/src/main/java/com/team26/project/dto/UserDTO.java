package com.team26.project.dto;

import com.team26.project.domain.User;
import com.team26.project.enums.UserRoles;

public class UserDTO {

    private String username;

    private String email;

    private Long id;
    private UserRoles role;
    private String password;

    public UserDTO() { // no-arg constructor
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User toEntity() {
        User user = new User();
        user.setUserId(this.id);
        user.setName(this.username);
        user.setEmail(this.email);
        user.setPassword(this.password);
        user.setRole(this.role);
        return user;
    }


}
