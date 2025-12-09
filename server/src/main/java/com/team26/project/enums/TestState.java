package com.team26.project.enums;

public enum TestState {
    CREATED,
    CHECKING,
    TEST_TAKEN,
    STANDARDISATION,
    MARKING,
    MODERATION,
    APPROVED;

    public TestState getNextState() {
        int nextIndex = this.ordinal() + 1;
        if (nextIndex >= values().length) {
            return this;
        }
        return values()[nextIndex];
    }
}
