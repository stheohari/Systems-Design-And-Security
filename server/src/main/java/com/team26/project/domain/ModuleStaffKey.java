package com.team26.project.domain;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModuleStaffKey implements Serializable {
    
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "module_code")
    private String moduleCode;

    public ModuleStaffKey() {}

    public ModuleStaffKey(Long userId, String moduleCode) {
        this.userId = userId;
        this.moduleCode = moduleCode;
    }

    // Getters and Setters

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public void setModuleCode(String moduleCode) {
        this.moduleCode = moduleCode;
    }

    // equals and hashCode

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ModuleStaffKey)) return false;
        ModuleStaffKey that = (ModuleStaffKey) o;
        return Objects.equals(userId, that.userId) &&
               Objects.equals(moduleCode, that.moduleCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, moduleCode);
    }
}
