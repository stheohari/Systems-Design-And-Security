package com.team26.project.domain;
import jakarta.persistence.*;

@Entity
@Table(name = "change_logs")
public class ChangeLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)#
    private Long changeLogId;
    private String summary;
    @ManyToOne
    @JoinColumn(name="changed_state_id", nullable=true)
    private AssessmentState changedState;

    @ManyToOne
    @JoinColumn (name = "author_id")
    private User author;

    public Long getChangeLogId() {
        return changeLogId;
    }
    public void setChangeLogId(Long changeLogId) {
        this.changeLogId = changeLogId;
    }
    public String getSummary() {
        return summary;
    }
    public void setSummary(String summary) {
        this.summary = summary;
    }
    public AssessmentState getChangedState() {
        return changedState;
    }
    public void setChangedState(AssessmentState changedState) {
        this.changedState = changedState;
    }
    public User getAuthor() {
        return author;
    }
    public void setAuthor(User author) {
        this.author = author;
    }
}