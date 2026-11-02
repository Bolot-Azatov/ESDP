package org.test.esdp.model;

public enum TranslationStatus {
    READY("Готов"),
    PARTIAL("Не полностью"),
    NONE("Нет");

    private final String label;

    TranslationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
