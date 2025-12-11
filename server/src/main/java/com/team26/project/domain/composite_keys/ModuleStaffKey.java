package com.team26.project.domain.composite_keys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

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
        if (!(o instanceof ModuleStaffKey that)) return false;
        return Objects.equals(userId, that.userId) &&
               Objects.equals(moduleCode, that.moduleCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, moduleCode);
    }
}
