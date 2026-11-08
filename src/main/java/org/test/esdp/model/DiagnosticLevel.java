package org.test.esdp.model;

public enum DiagnosticLevel {
    LOW,
    MODERATE,
    HIGH;

    public static DiagnosticLevel of(int score, int maxScore) {
        if (maxScore <= 0) {
            return LOW;
        }
        int percent = score * 100 / maxScore;
        if (percent <= 33) {
            return LOW;
        }
        if (percent <= 66) {
            return MODERATE;
        }
        return HIGH;
    }
}
