package com.team26.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.team26.project.domain.ModuleStaff;
import com.team26.project.domain.ModuleStaffKey;

public interface ModuleStaffRepository extends JpaRepository< ModuleStaff, ModuleStaffKey> {
    List<ModuleStaff> findByModule_ModuleCode(String moduleCode);
    List<ModuleStaff> findByUser_UserId(Long userId);
}