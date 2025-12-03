package com.team26.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Module;

public interface AssessmentRepository extends JpaRepository<Assessment , Long> {
    List<Assessment> findByModule(Module module);
}
