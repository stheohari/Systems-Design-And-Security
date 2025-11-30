package com.team26.project.domain;
import java.time.LocalDateTime;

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
    private Long stateId;

    @ManyToOne
    @JoinColumn(name = "assesment_id")
    private Assesment assesment;

    @ManyToOne
    @JoinColumn(name = "progressing_by_user_id")
    private User progressingByUser;

    private String state;
    private LocalDateTime timestamp;

    //getters and setters
    public Long getStateIdId() {
        return stateId;
    }
    public void setStateId(Long stateId) {
        this.stateId = stateId;
    }
    public String getState() {
        return state;
    }
    public void setState(String state) {
        this.state = state;
    }
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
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
