package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseText;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.dto.ItemText;
import org.test.esdp.dto.ModuleText;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.CourseTranslation;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.ModuleItemTranslation;
import org.test.esdp.model.ModuleTranslation;
import org.test.esdp.repository.CourseTranslationRepository;
import org.test.esdp.repository.ModuleItemTranslationRepository;
import org.test.esdp.repository.ModuleTranslationRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentTranslationServiceImplTest {

    @Mock
    private CourseTranslationRepository courseTranslationRepository;
    @Mock
    private ModuleTranslationRepository moduleTranslationRepository;
    @Mock
    private ModuleItemTranslationRepository moduleItemTranslationRepository;

    @InjectMocks
    private ContentTranslationServiceImpl translationService;

    private Course course;
    private Module module;
    private ModuleItem lesson;
    private ModuleItem practice;

    @BeforeEach
    void setUp() {
        course = new Course();
        course.setId(1L);
        course.setTitle("Мозг без стресса");
        course.setDescription("Описание курса");
        course.setAudience("Для всех");

        module = new Module();
        module.setId(10L);
        module.setCourse(course);
        module.setTitle("Модуль 1");
        module.setGoal("Цель модуля");

        lesson = new ModuleItem();
        lesson.setId(100L);
        lesson.setModule(module);
        lesson.setTitle("Урок");
        lesson.setContent("Текст урока");
        lesson.setVideoUrl("https://www.youtube.com/embed/aqz-KE-bpKQ");

        practice = new ModuleItem();
        practice.setId(101L);
        practice.setModule(module);
        practice.setTitle("Практика");
        practice.setContent("Задание");
    }

    @Test
    void russianCourseTextIsReturnedAsIs() {
        CourseText text = translationService.getCourseText(course, ContentLanguage.RU);

        assertEquals("Мозг без стресса", text.getTitle());
        assertEquals("Описание курса", text.getDescription());
        assertEquals("Для всех", text.getAudience());
        verifyNoInteractions(courseTranslationRepository);
    }

    @Test
    void emptyTranslatedFieldsAreTakenFromRussian() {
        CourseTranslation translation = new CourseTranslation();
        translation.setTitle("Brain without stress");
        translation.setDescription("  ");
        translation.setAudience(null);
        when(courseTranslationRepository.findByCourseIdAndLang(1L, "en")).thenReturn(Optional.of(translation));

        CourseText text = translationService.getCourseText(course, ContentLanguage.EN);

        assertEquals("Brain without stress", text.getTitle());
        assertEquals("Описание курса", text.getDescription());
        assertEquals("Для всех", text.getAudience());
    }

    @Test
    void courseWithoutTranslationIsShownInRussian() {
        when(courseTranslationRepository.findByCourseIdAndLang(1L, "ky")).thenReturn(Optional.empty());

        CourseText text = translationService.getCourseText(course, ContentLanguage.KY);

        assertEquals("Мозг без стресса", text.getTitle());
        assertEquals("Описание курса", text.getDescription());
    }

    @Test
    void russianStructureUsesBaseTextsWithoutLookups() {
        CourseTexts texts = translationService.getTexts(structure(), ContentLanguage.RU);

        assertEquals("Мозг без стресса", texts.getCourseTitle());
        ItemText item = texts.item(lesson);
        assertEquals("Текст урока", item.getContent());
        assertTrue(item.isTranslated());
        verifyNoInteractions(courseTranslationRepository, moduleTranslationRepository, moduleItemTranslationRepository);
    }

    @Test
    void incompleteItemTranslationIsNotUsed() {
        ModuleItemTranslation incomplete = new ModuleItemTranslation();
        incomplete.setItem(lesson);
        incomplete.setLang("en");
        incomplete.setTitle("Lesson");
        incomplete.setContent("");
        stubTranslations(List.of(), List.of(incomplete));

        CourseTexts texts = translationService.getTexts(structure(), ContentLanguage.EN);

        assertFalse(texts.getItems().containsKey(100L));
        ItemText item = texts.item(lesson);
        assertEquals("Урок", item.getTitle());
        assertEquals("Текст урока", item.getContent());
        assertFalse(item.isTranslated());
    }

    @Test
    void completeItemTranslationIsUsedWithRussianVideoAsFallback() {
        ModuleItemTranslation complete = new ModuleItemTranslation();
        complete.setItem(lesson);
        complete.setLang("en");
        complete.setTitle("Lesson");
        complete.setContent("Lesson text");
        stubTranslations(List.of(), List.of(complete));

        CourseTexts texts = translationService.getTexts(structure(), ContentLanguage.EN);

        ItemText item = texts.item(lesson);
        assertEquals("Lesson", item.getTitle());
        assertEquals("Lesson text", item.getContent());
        assertEquals("https://www.youtube.com/embed/aqz-KE-bpKQ", item.getVideoUrl());
        assertTrue(item.isTranslated());
        assertFalse(texts.item(practice).isTranslated());
    }

    @Test
    void emptyModuleGoalIsTakenFromRussian() {
        ModuleTranslation moduleTranslation = new ModuleTranslation();
        moduleTranslation.setModule(module);
        moduleTranslation.setLang("en");
        moduleTranslation.setTitle("Module 1");
        moduleTranslation.setGoal("");
        stubTranslations(List.of(moduleTranslation), List.of());

        CourseTexts texts = translationService.getTexts(structure(), ContentLanguage.EN);

        ModuleText text = texts.module(module);
        assertEquals("Module 1", text.getTitle());
        assertEquals("Цель модуля", text.getGoal());
    }

    private void stubTranslations(List<ModuleTranslation> modules, List<ModuleItemTranslation> items) {
        when(courseTranslationRepository.findByCourseIdAndLang(1L, "en")).thenReturn(Optional.empty());
        when(moduleTranslationRepository.findByModuleCourseIdAndLang(1L, "en")).thenReturn(modules);
        when(moduleItemTranslationRepository.findByItemModuleCourseIdAndLang(1L, "en")).thenReturn(items);
    }

    private CourseStructure structure() {
        return new CourseStructure(course, List.of(new ModuleView(module, List.of(lesson, practice), 1)));
    }
}
