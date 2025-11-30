package com.team26.project.dto;

import com.team26.project.domain.Module;

public class ModuleDTO {

    private String code;

    private String title;

    private Long leadId;

    public ModuleDTO() { // no arg constructor
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getLeadId() {
        return leadId;
    }

    public void setLeadId(Long leadId) {
        this.leadId = leadId;
    }

    public Module toEntity() {
        Module entity = new Module();
        entity.setTitle(this.title);
        if (this.code != null) {
            entity.setCode(this.code);
        }
        return entity;
    }

}
