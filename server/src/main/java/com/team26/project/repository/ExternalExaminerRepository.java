package com.team26.project.repository;

import com.team26.project.domain.ExternalExaminer;
import com.team26.project.domain.User;
import com.team26.project.domain.composite_keys.ModuleStaffKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExternalExaminerRepository extends JpaRepository<ExternalExaminer, ModuleStaffKey> {
    boolean existsByUser(User user);

    List<Module> findAllModuleById_UserId(Long id);
}
