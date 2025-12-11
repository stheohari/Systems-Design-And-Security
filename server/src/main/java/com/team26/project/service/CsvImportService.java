package com.team26.project.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.team26.project.domain.Assessment;
import com.team26.project.domain.Module;
import com.team26.project.domain.ModuleStaff;
import com.team26.project.domain.ModuleStaffKey;
import com.team26.project.domain.User;
import com.team26.project.dto.CsvImportResult;
import com.team26.project.enums.AssessmentType;
import com.team26.project.enums.ModuleRole;
import com.team26.project.repository.AssessmentRepository;
import com.team26.project.repository.ModuleRepository;
import com.team26.project.repository.ModuleStaffRepository;
import com.team26.project.repository.UserRepository;

@Service
@Transactional
public class CsvImportService {

    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final AssessmentRepository assessmentRepository;
    private final ModuleStaffRepository moduleStaffRepository;

    public CsvImportService(ModuleRepository moduleRepository,
                           UserRepository userRepository,
                           AssessmentRepository assessmentRepository,
                           ModuleStaffRepository moduleStaffRepository) {
        this.moduleRepository = moduleRepository;
        this.userRepository = userRepository;
        this.assessmentRepository = assessmentRepository;
        this.moduleStaffRepository = moduleStaffRepository;
    }

    public CsvImportResult processCsv(MultipartFile csv) {
        List<String> errors = new ArrayList<>();
        List<String> createdModules = new ArrayList<>();
        int totalProcessed = 0;

        try {
            Reader reader = new BufferedReader(new InputStreamReader(csv.getInputStream(), StandardCharsets.UTF_8));
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setSkipHeaderRecord(true)
                    .setTrim(true)
                    .setIgnoreEmptyLines(true)
                    .build();
            CSVParser parser = new CSVParser(reader, format);

            for (CSVRecord record : parser) {
                totalProcessed++;
                long lineNumber = record.getRecordNumber() + 1;

                try {
                    String moduleCode = processRecord(record, lineNumber, errors);
                    if (moduleCode != null) {
                        createdModules.add(moduleCode);
                    }
                } catch (Exception e) {
                    errors.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }

            parser.close();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to read CSV file: " + e.getMessage());
        }

        return new CsvImportResult(totalProcessed, createdModules.size(), errors, createdModules);
    }

    private String processRecord(CSVRecord record, long lineNumber, List<String> errors) {
        if (record.size() < 6) {
            errors.add("Line " + lineNumber + ": Not enough columns. Expected at least 6 (Module Code, Title, Lead Email, Staff Emails, Assessment Type, Assessment Title)");
            return null;
        }

        String moduleCode = record.get(0).trim();
        String moduleTitle = record.get(1).trim();
        String leadEmail = record.get(2).trim();
        String staffEmails = record.get(3).trim();

        if (moduleCode.isEmpty()) {
            errors.add("Line " + lineNumber + ": Module code is required");
            return null;
        }

        if (moduleTitle.isEmpty()) {
            errors.add("Line " + lineNumber + ": Module title is required");
            return null;
        }

        if (moduleRepository.existsById(moduleCode)) {
            errors.add("Line " + lineNumber + ": Module with code '" + moduleCode + "' already exists");
            return null;
        }

        Optional<User> leadOpt = userRepository.findByEmail(leadEmail);
        if (leadOpt.isEmpty()) {
            errors.add("Line " + lineNumber + ": Module lead with email '" + leadEmail + "' not found in system");
            return null;
        }

        List<AssessmentData> assessments = new ArrayList<>();
        for (int i = 4; i < record.size() - 1; i += 2) {
            String typeStr = record.get(i).trim().toUpperCase();
            String title = (i + 1 < record.size()) ? record.get(i + 1).trim() : "";

            if (typeStr.isEmpty() && title.isEmpty()) {
                continue;
            }

            if (typeStr.isEmpty()) {
                errors.add("Line " + lineNumber + ": Assessment type is empty for title '" + title + "'");
                return null;
            }

            if (title.isEmpty()) {
                errors.add("Line " + lineNumber + ": Assessment title is empty for type '" + typeStr + "'");
                return null;
            }

            AssessmentType type = parseAssessmentType(typeStr);
            if (type == null) {
                errors.add("Line " + lineNumber + ": Invalid assessment type '" + typeStr + "'. Use CW, EXAM, or TEST");
                return null;
            }

            assessments.add(new AssessmentData(type, title));
        }

        if (assessments.isEmpty()) {
            errors.add("Line " + lineNumber + ": At least one assessment is required");
            return null;
        }

        Module module = new Module();
        module.setModuleCode(moduleCode);
        module.setModuleTitle(moduleTitle);
        module.setModuleLead(leadOpt.get());
        moduleRepository.save(module);

        if (!staffEmails.isEmpty()) {
            String[] emails = staffEmails.split(",");
            for (String email : emails) {
                String trimmedEmail = email.trim();
                if (trimmedEmail.isEmpty()) {
                    continue;
                }

                Optional<User> staffOpt = userRepository.findByEmail(trimmedEmail);
                if (staffOpt.isPresent()) {
                    User staff = staffOpt.get();
                    if (!staff.getUserId().equals(leadOpt.get().getUserId())) {
                        ModuleStaffKey key = new ModuleStaffKey();
                        key.setUserId(staff.getUserId());
                        key.setModuleCode(moduleCode);

                        if (!moduleStaffRepository.existsById(key)) {
                            ModuleStaff moduleStaff = new ModuleStaff();
                            moduleStaff.setId(key);
                            moduleStaff.setUser(staff);
                            moduleStaff.setModule(module);
                            moduleStaff.setRole(ModuleRole.SETTER);
                            moduleStaffRepository.save(moduleStaff);
                        }
                    }
                }
            }
        }

        for (AssessmentData data : assessments) {
            Assessment assessment = new Assessment();
            assessment.setModule(module);
            assessment.setType(data.type.name());
            assessment.setTitle(data.title);
            assessment.setSetter(leadOpt.get());
            assessmentRepository.save(assessment);
        }

        return moduleCode;
    }

    private AssessmentType parseAssessmentType(String typeStr) {
        switch (typeStr.toUpperCase()) {
            case "CW":
            case "COURSEWORK":
                return AssessmentType.CW;
            case "EXAM":
            case "EXAMINATION":
                return AssessmentType.EXAM;
            case "TEST":
                return AssessmentType.TEST;
            default:
                return null;
        }
    }

    private static class AssessmentData {
        AssessmentType type;
        String title;

        AssessmentData(AssessmentType type, String title) {
            this.type = type;
            this.title = title;
        }
    }
}
