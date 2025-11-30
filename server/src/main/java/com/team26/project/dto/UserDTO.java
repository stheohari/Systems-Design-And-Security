package com.team26.project.dto;

public class UserDTO {

    private String username;

    private Long id;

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

}
