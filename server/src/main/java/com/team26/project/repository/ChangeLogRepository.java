package com.team26.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.AssessmentState;
import com.team26.project.domain.ChangeLog;
import com.team26.project.domain.User;

public interface ChangeLogRepository extends JpaRepository< ChangeLog, Long> {
    List<ChangeLog> findByChangedState(AssessmentState changedState);
    List<ChangeLog> findByAuthor(User author);
    List<ChangeLog> findByChangedState_Assessment(Assessment assessment);
}
