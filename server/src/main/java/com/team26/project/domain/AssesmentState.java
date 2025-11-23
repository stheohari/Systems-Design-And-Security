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
@Table(name = "assesment_states")

public class AssesmentState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long progressId;
    private LocalDate date;
    private String stateType;

    @ManyToOne
    @JoinColumn(name = "assesment_id")
    private Assesment assesment;

    @ManyToOne
    @JoinColumn(name = "progressing_by_user_id")
    private User progressingByUser;

    //getters and setters
    public Long getProgressId() {
        return progressId;
    }
    public void setProgressId(Long progressId) {
        this.progressId = progressId;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }
    public String getStateType() {
        return stateType;
    }
    public void setStateType(String stateType) {
        this.stateType = stateType;
    }
    public Assesment getAssesment() {
        return assesment;
    }
    public void setAssesment(Assesment assesment) {
        this.assesment = assesment;
    }
    public User getProgressingByUser() {
        return progressingByUser;
    }
    public void setProgressingByUser(User progressingByUser) {
        this.progressingByUser = progressingByUser;
    }
    
}
