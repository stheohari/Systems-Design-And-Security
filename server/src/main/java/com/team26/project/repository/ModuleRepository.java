package com.team26.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.team26.project.domain.Module;

public interface ModuleRepository extends JpaRepository< Module, String> {
    
}
