package com.team26.project.repository;

import com.team26.project.domain.Module;
import com.team26.project.domain.ModuleStaff;
import com.team26.project.domain.User;
import com.team26.project.domain.composite_keys.ModuleStaffKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModuleStaffRepository extends JpaRepository< ModuleStaff, ModuleStaffKey> {
    List<ModuleStaff> findById_ModuleCode(String moduleCode);
    List<ModuleStaff> findById_UserId(Long userId);

    boolean existsByUser(User user);

    List<User> findAllByModuleCode(String moduleCode);

    List<Module> findAllModuleById_UserId(Long id);
}