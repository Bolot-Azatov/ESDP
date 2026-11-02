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
                && (!hasText(course.getDescription()) || hasText(translation.getDescription()));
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
