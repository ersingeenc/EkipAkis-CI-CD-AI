package com.ekipakis.aiagent;

public record TestResult(
        String scenarioId,
        String description,
        int expectedStatus,
        int actualStatus,
        boolean passed,
        String message) {
}
