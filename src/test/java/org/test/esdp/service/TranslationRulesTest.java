package org.test.esdp.service;

import org.junit.jupiter.api.Test;
import org.test.esdp.model.Course;
import org.test.esdp.model.CourseTranslation;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.ModuleItemTranslation;
import org.test.esdp.model.ModuleTranslation;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TranslationRulesTest {

    @Test
    void hasTextIgnoresNullAndBlank() {
        assertFalse(TranslationRules.hasText(null));
        assertFalse(TranslationRules.hasText("   "));
        assertTrue(TranslationRules.hasText("текст"));
    }

    @Test
    void orBaseUsesBaseWhenTranslationEmpty() {
        assertEquals("Курс", TranslationRules.orBase(" ", "Курс"));
        assertEquals("Course", TranslationRules.orBase("Course", "Курс"));
    }

    @Test
    void courseCompleteWhenAllFilledBaseFieldsTranslated() {
        Course course = Course.builder().title("Курс").description("Описание").build();
        CourseTranslation translation = new CourseTranslation();
        translation.setTitle("Course");
        translation.setDescription("Description");

        assertTrue(TranslationRules.isComplete(course, translation));
    }

    @Test
    void courseIncompleteWhenFieldMissingOrNoTranslation() {
        Course course = Course.builder().title("Курс").description("Описание").build();
        CourseTranslation translation = new CourseTranslation();
        translation.setTitle("Course");

        assertFalse(TranslationRules.isComplete(course, translation));
        assertFalse(TranslationRules.isComplete(course, (CourseTranslation) null));
    }

    @Test
    void itemCompleteRules() {
        ModuleItem item = new ModuleItem();
        item.setContent("Текст");
        ModuleItemTranslation translation = new ModuleItemTranslation();
        translation.setTitle("Lesson");

        assertFalse(TranslationRules.isComplete(item, translation));
        translation.setContent("Text");
        assertTrue(TranslationRules.isComplete(item, translation));
        translation.setTitle("");
        assertFalse(TranslationRules.isComplete(item, translation));
    }

    @Test
    void moduleCompleteNeedsGoalAndAllItems() {
        Module module = new Module();
        module.setGoal("Цель");
        ModuleItem item = new ModuleItem();
        item.setId(7L);
        ModuleTranslation translation = new ModuleTranslation();
        translation.setTitle("Module");
        translation.setGoal("Goal");
        ModuleItemTranslation itemTranslation = new ModuleItemTranslation();
        itemTranslation.setTitle("Lesson");

        assertTrue(TranslationRules.isComplete(module, translation, List.of(item), Map.of(7L, itemTranslation)));
        assertFalse(TranslationRules.isComplete(module, translation, List.of(item), Map.of()));

        translation.setGoal(null);
        assertFalse(TranslationRules.isComplete(module, translation, List.of(), Map.of()));
        assertFalse(TranslationRules.isComplete(module, null, List.of(), Map.of()));
    }
}
