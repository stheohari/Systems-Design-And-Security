package com.team26.project.dto;
import java.time.LocalDate;
import com.team26.project.domain.*;
import com.team26.project.domain.Module;


public class AssessmentDTO {
    private Long assessmentId;
    private String type;
    private String title;
    private String moduleCode;
    private Long setterId;
    private Long checkerId;
    private Long currentStateId;
    private boolean teamMarked;
    private boolean autograded;
    private LocalDate date;

    public AssessmentDTO() {}
    // Getters and Setters
    public Long getAssessmentId() {
        return assessmentId;
    }
    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getModuleCode() {
        return moduleCode;
    }
    public void setModuleCode(String moduleCode) {
        this.moduleCode = moduleCode;
    }
    public Long getSetterId() {
        return setterId;
    }
    public void setSetterId(Long setterId) {
        this.setterId = setterId;
    }
    public Long getCheckerId() {
        return checkerId;
    }
    public void setCheckerId(Long checkerId) {
        this.checkerId = checkerId;
    }
    public Long getCurrentStateId() {
        return currentStateId;
    }
    public void setCurrentStateId(Long currentStateId) {
        this.currentStateId = currentStateId;
    }
    public boolean isTeamMarked() {
        return teamMarked;
    }
    public void setTeamMarked(boolean teamMarked) {
        this.teamMarked = teamMarked;
    }
    public boolean isAutograded() {
        return autograded;
    }
    public void setAutograded(boolean autograded) {
        this.autograded = autograded;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }
    public Assessment toEntity(Module module, User setter, User checker, AssessmentState currentState) {
        Assessment assessment = new Assessment();
        assessment.setAssessmentId(this.assessmentId);
        assessment.setType(this.type);
        assessment.setTitle(this.title);
        assessment.setModule(module);
        assessment.setSetter(setter);
        assessment.setChecker(checker);
        assessment.setCurrentState(currentState);
        assessment.setTeamMarked(this.teamMarked);
        assessment.setAutograded(this.autograded);
        assessment.setDate(this.date);
        return assessment;
    }
}