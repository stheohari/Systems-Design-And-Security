package com.team26.project.enums;

public enum CourseworkState {
    CREATED,
    CHECKING,
    RELEASED,
    DEADLINE_PASSED,
    STANDARDISATION,
    MARKING,
    MODERATION,
    APPROVED;

    public CourseworkState getNextState() {
        int nextIndex = this.ordinal() + 1;
        if (nextIndex >= values().length) {
            return this;
        }
        return values()[nextIndex];
    }
}
