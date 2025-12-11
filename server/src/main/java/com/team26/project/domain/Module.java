package com.team26.project.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "modules")
public class Module {
    @Id
    private String code;
    private String moduleTitle;
    @ManyToOne
    @JoinColumn(name = "module_lead_id")
    private User moduleLead;

    @ManyToOne
    @JoinColumn(name = "moderator_id")
    private User moderator;

    //getters and setters
    public String getCode() {
        return code;
    }
    public void getCode(String moduleCode) {
        this.code = moduleCode;
    }
    public String getModuleTitle() {
        return moduleTitle;
    }
    public void setModuleTitle(String moduleTitle) {
        this.moduleTitle = moduleTitle;
    }
    public User getModuleLead() {
        return moduleLead;
    }
    public void setModuleLead(User moduleLead) {
        this.moduleLead = moduleLead;
    }
    public User getModerator() {
        return moderator;
    }
    public void setModerator(User moderator) {
        this.moderator = moderator;
    }

}
