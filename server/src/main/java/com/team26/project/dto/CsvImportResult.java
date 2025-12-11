package com.team26.project.dto;

import java.util.ArrayList;
import java.util.List;

public class CsvImportResult {

    private int totalProcessed;
    private int successCount;
    private List<String> errors;
    private List<String> createdModules;

    public CsvImportResult() {
        this.errors = new ArrayList<>();
        this.createdModules = new ArrayList<>();
    }

    public CsvImportResult(int totalProcessed, int successCount, List<String> errors, List<String> createdModules) {
        this.totalProcessed = totalProcessed;
        this.successCount = successCount;
        this.errors = errors;
        this.createdModules = createdModules;
    }

    public int getTotalProcessed() {
        return totalProcessed;
    }

    public void setTotalProcessed(int totalProcessed) {
        this.totalProcessed = totalProcessed;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }

    public List<String> getCreatedModules() {
        return createdModules;
    }

    public void setCreatedModules(List<String> createdModules) {
        this.createdModules = createdModules;
    }
}
