package com.team26.project.domain;

import jakarta.persistence.*;

@Entity
@Table(name="teaching_support_staff")
public class TeachingSupportStaff {
    @Id
    private Long id;
    @OneToOne
    @MapsId
    @JoinColumn(name="user_id")
    private User user;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public User getUser() {
        return user;
    }
}
