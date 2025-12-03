package com.team26.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByAssessment(Assessment assessment);

    
}

