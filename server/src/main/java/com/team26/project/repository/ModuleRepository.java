package com.team26.project.repository;

import com.team26.project.domain.Module;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModuleRepository extends JpaRepository<Module, Integer> {
    List<Module> findModuleByLead_Name(String name);
}
