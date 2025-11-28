package com.team26.project.domain;
import com.team26.project.dto.UserDTO;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String password;
    private String name;
    @Column(nullable = false)
    private String roles;

    public User(String name, String password, String roles) {
        this.name = name;
        this.password = password;
        this.roles = "ROLE_USER";
    }

    public User() {}

    //getters and setters
    public Long getUserId(){
        return id;
    }
    public void setUserId(Long userId){
        this.id = userId;
    }
    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public String getPassword(){
        return password;
    }
    public void setPassword(String password){
        this.password = password;
    }
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    public UserDTO toDto() {
        UserDTO dto = new UserDTO();
        dto.setId(this.id);
        dto.setUsername(this.name);
        return dto;
    }

    public String getRoles() {
        return roles;
    }
}