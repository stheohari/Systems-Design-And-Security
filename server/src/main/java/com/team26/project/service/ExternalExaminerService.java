package com.team26.project.service;

import com.team26.project.repository.ExternalExaminerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExternalExaminerService {
    private final ExternalExaminerRepository externalExaminerRepository;

    public ExternalExaminerService(ExternalExaminerRepository externalExaminerRepository) {
        this.externalExaminerRepository = externalExaminerRepository;
    }

    public List<Module> getModulesById(Long id) {
        return externalExaminerRepository.findAllModuleById_UserId(id);
    }
}
