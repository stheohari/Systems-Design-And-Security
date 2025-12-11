package com.team26.project.repository;

import com.team26.project.domain.TeachingSupportStaff;
import com.team26.project.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeachingSupportStaffRepository extends JpaRepository<TeachingSupportStaff, Long> {
    boolean existsByUser(User user);
}