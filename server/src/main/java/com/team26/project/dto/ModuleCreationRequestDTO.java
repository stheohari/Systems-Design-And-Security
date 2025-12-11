package com.team26.project.dto;

import jakarta.validation.constraints.NotEmpty;
public class ModuleCreationRequestDTO {
    @NotEmpty
    private String moduleTitle;
    @NotEmpty
    private String moduleCode;
    @NotEmpty
    private Long moduleLeadId;
    private Long moderatorId;

    public String getModuleTitle() {
        return moduleTitle;
    }
    public void setModuleTitle(String moduleTitle) {
        this.moduleTitle = moduleTitle;
    }
    public String getModuleCode() {
        return moduleCode;
    }
    public void setModuleCode(String moduleCode) {
        this.moduleCode = moduleCode;
    }
    public Long getModuleLeadId() {
        return moduleLeadId;
    }
    public void setModuleLeadId(Long moduleLead) {
        this.moduleLeadId = moduleLead;
    }
    public Long getModeratorId() {
        return moderatorId;
    }
    public void setModeratorId(Long moderatorId) {
        this.moderatorId = moderatorId;
    }

}
