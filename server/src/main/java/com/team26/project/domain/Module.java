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
    private User lead;

    @ManyToOne 
    @JoinColumn(name = "moderator_id")
    private User moderator;

    //getters and setters
    public String getCode() {
        return moduleCode;
    }
    public void setCode(String moduleCode) {
        this.moduleCode = moduleCode;
    }
    public String getTitle() {
        return moduleTitle;
    }
    public void setTitle(String moduleTitle) {
        this.moduleTitle = moduleTitle;
    }
    public User getLead() {
        return lead;
    }
    public void setLead(User moduleLead) {
        this.lead = moduleLead;
    }
    public User getModerator() {
        return moderator;
    }
    public void setModerator(User moderator) {
        this.moderator = moderator;
    }


    public ModuleDTO toDto() {
        ModuleDTO dto = new ModuleDTO();
        dto.setCode(this.moduleCode);
        dto.setTitle(this.moduleTitle);
        dto.setLeadId(this.lead.getUserId());
        return dto;
    }
}
