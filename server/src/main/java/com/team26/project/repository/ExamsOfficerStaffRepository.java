package com.team26.project.repository;

import com.team26.project.domain.ExamsOfficerStaff;
import com.team26.project.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamsOfficerStaffRepository extends JpaRepository<ExamsOfficerStaff, Long>  {
    boolean existsByUser(User user);
}
