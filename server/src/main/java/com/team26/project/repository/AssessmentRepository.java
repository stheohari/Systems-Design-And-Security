package com.team26.project.repository;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Module;
import com.team26.project.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentRepository extends JpaRepository<Assessment , Long> {
    List<Assessment> findByModule(Module module);

    boolean existsByChecker(User user);
    boolean existsBySetter(User user);

    boolean existsByCheckerAndModuleCode(User user, String moduleCode);
    boolean existsBySetterAndModuleCode(User user, String moduleCode);
}
