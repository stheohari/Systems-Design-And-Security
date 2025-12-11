package com.team26.project.domain;

import com.team26.project.domain.composite_keys.ModuleStaffKey;
import jakarta.persistence.*;

@Entity
@Table(name="module_staff")
public class ModuleStaff {
     // Composite primary key
    @EmbeddedId
    private ModuleStaffKey id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name ="user_id")
    private User user;
    
    @ManyToOne
    @MapsId("moduleCode")
    @JoinColumn(name = "module_code")
    private Module module;

    private String role;

    //Getters and Setters
    
    public ModuleStaffKey getId() {
        return id;
    }

    public void setId(ModuleStaffKey id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Module getModule() {
        return module;
    }

    public void setModule(Module module) {
        this.module = module;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

}
