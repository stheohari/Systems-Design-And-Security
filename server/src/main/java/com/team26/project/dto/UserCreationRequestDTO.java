package com.team26.project.dto;

import jakarta.validation.constraints.*;

public class UserCreationRequestDTO {

    @NotNull(message = "cannot be null")
    @Size(max = 50, message = "must be less than 50 characters in length")
    @Email
    private String email;

//    @Size(min = 8, message = "must be at least 8 characters in length")
//    @Pattern(
//            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).*$",
//            message = "Password must contain at least one digit, one lowercase, one uppercase letter, one special character, and no spaces"
//    )
//    private String password;

    @NotEmpty
    private String name;

    @NotNull(message="cannot be null")
    private String role;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
