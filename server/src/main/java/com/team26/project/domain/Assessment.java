 package com.team26.project.domain;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
@Entity
@Table(name = "assessments")
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long assessmentId;

    @ManyToOne
    @JoinColumn(name = "module_code")
    private Module module;

    private String type;
    private String title;

    @ManyToOne
    @JoinColumn(name = "setter_id")
    private User setter;

    @ManyToOne
    @JoinColumn(name = "checker_id")
    private User checker;

    @ManyToOne
    @JoinColumn(name = "current_State_id")   // FK column in Assessments table
    private AssessmentState currentState;
    
    private boolean teamMarked;
    private boolean autograded;
    private LocalDate date;

    //getters and setters
    public Long getAssessmentId() {
        return assessmentId;
    }
    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }
    public Module getModule() {
        return module;
    }
    public void setModule(Module module) {
        this.module = module;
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
    public User getSetter() {
        return setter;
    }
    public void setSetter(User setter) {
        this.setter = setter;
    }
    public User getChecker() {
        return checker;
    }
    public void setChecker(User checker) {
        this.checker = checker;
    }
    public AssessmentState getCurrentState() {
        return currentState;
    }
    public void setCurrentState(AssessmentState currentState){
        this.currentState = currentState;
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
    
}
