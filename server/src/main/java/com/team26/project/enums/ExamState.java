package com.team26.project.enums;

public enum ExamState {
    CREATED,
    CHECKER_REVIEW,
    EXAMS_OFFICER_CHECK,
    EXTERNAL_EXAMINER_REVIEW,
    SETTER_RESPONSE,
    FINAL_CHECK,
    LOCKED,
    EXAM_TAKEN,
    STANDARDISATION,
    MARKING,
    ADMIN_CHECK,
    MODERATION,
    APPROVED;

    public ExamState getNextState() {
        int nextIndex = this.ordinal() + 1;
        if (nextIndex >= values().length) {
            return this;
        }
        return values()[nextIndex];
    }
}
