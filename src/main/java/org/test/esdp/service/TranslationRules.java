package org.test.esdp.service;

import org.test.esdp.model.Course;
import org.test.esdp.model.CourseTranslation;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.ModuleItemTranslation;
import org.test.esdp.model.ModuleTranslation;

import java.util.Collection;
import java.util.Map;

public final class TranslationRules {

    private TranslationRules() {
    }

    public static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public static String orBase(String translated, String base) {
        return hasText(translated) ? translated : base;
    }

    public static boolean isComplete(Course course, CourseTranslation translation) {
        return translation != null
                && hasText(translation.getTitle())
                && covers(course.getDescription(), translation.getDescription())
                && covers(course.getAudience(), translation.getAudience())
                && covers(course.getProblems(), translation.getProblems())
                && covers(course.getResults(), translation.getResults())
                && covers(course.getFormatInfo(), translation.getFormatInfo())
                && covers(course.getDurationInfo(), translation.getDurationInfo())
                && covers(course.getMaterialsInfo(), translation.getMaterialsInfo())
                && covers(course.getCuratorInfo(), translation.getCuratorInfo())
                && covers(course.getCertificateRules(), translation.getCertificateRules());
    }

    private static boolean covers(String base, String translated) {
        return !hasText(base) || hasText(translated);
    }

    public static boolean isComplete(ModuleItem item, ModuleItemTranslation translation) {
        return translation != null
                && hasText(translation.getTitle())
                && (!hasText(item.getContent()) || hasText(translation.getContent()));
    }

    public static boolean isComplete(Module module, ModuleTranslation translation,
                                     Collection<ModuleItem> activeItems,
                                     Map<Long, ModuleItemTranslation> itemTranslations) {
        return translation != null
                && hasText(translation.getTitle())
                && (!hasText(module.getGoal()) || hasText(translation.getGoal()))
                && activeItems.stream().allMatch(item -> isComplete(item, itemTranslations.get(item.getId())));
    }
}
