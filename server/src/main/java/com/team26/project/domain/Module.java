package com.team26.project.domain;

import com.team26.project.dto.ModuleDTO;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "modules")
public class Module {
    @Id
    private String moduleCode;
    private String moduleTitle;
    @ManyToOne
    @JoinColumn(name = "module_lead_id")
    private User moduleLead;

    @ManyToOne 
    @JoinColumn(name = "moderator_id")
    private User moderator;

    //getters and setters
    public String getModuleCode() {
        return moduleCode;
    }
    public void setModuleCode(String moduleCode) {
        this.moduleCode = moduleCode;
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

    public ModuleDTO toDto() {
        ModuleDTO moduleDTO = new ModuleDTO();
        moduleDTO.setCode(this.moduleCode);
        moduleDTO.setTitle(this.moduleTitle);
        moduleDTO.setLeadId(this.moduleLead.getUserId());
        moduleDTO.setModerator(this.moderator.getUserId());

        return moduleDTO;
    }
}
