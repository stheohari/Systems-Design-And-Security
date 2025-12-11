package com.team26.project.repository;

import com.team26.project.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.team26.project.domain.Module;

public interface ModuleRepository extends JpaRepository< Module, String> {
    boolean existsByModuleLead(User moduleLead);

    boolean existsByModerator(User moderator);

    boolean existsByCodeAndModuleLead(String moduleCode, User user);

    boolean existsByCodeAndModerator(String moduleCode, User user);
}
