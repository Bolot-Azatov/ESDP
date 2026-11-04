package org.test.esdp.model;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum ContentLanguage {
    RU("ru", "Русский"),
    KY("ky", "Кыргызча"),
    EN("en", "English");

    public static final ContentLanguage BASE = RU;

    private final String code;
    private final String label;

    ContentLanguage(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public boolean isBase() {
        return this == BASE;
    }

    public Locale toLocale() {
        return Locale.forLanguageTag(code);
    }

    public static Locale localeOf(String code) {
        return of(code).orElse(BASE).toLocale();
    }

    public static Optional<ContentLanguage> of(String code) {
        return Arrays.stream(values())
                .filter(language -> language.code.equalsIgnoreCase(code))
                .findFirst();
    }

    public static ContentLanguage from(Locale locale) {
        return locale == null ? BASE : of(locale.getLanguage()).orElse(BASE);
    }

    public static List<ContentLanguage> translations() {
        return Arrays.stream(values())
                .filter(language -> !language.isBase())
                .toList();
    }
}
