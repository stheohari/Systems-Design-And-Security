package com.team26.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team26.project.domain.ChangeLog;

public interface ChangeLogRepository extends JpaRepository< ChangeLog, Long> {
    
}
