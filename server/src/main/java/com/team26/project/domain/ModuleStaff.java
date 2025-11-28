package com.team26.project.domain;

import com.team26.project.enums.ModuleRole;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;

@Entity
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

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private ModuleRole role;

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

    public ModuleRole getRole() {
        return role;
    }

    public void setRole(ModuleRole role) {
        this.role = role;
    }
}
