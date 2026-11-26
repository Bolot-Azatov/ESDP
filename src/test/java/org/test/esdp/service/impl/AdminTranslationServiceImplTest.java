package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseTranslationForm;
import org.test.esdp.dto.ItemTranslationForm;
import org.test.esdp.dto.ModuleTranslationForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.CourseTranslation;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.ModuleItemTranslation;
import org.test.esdp.model.ModuleTranslation;
import org.test.esdp.model.TranslationStatus;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.CourseTranslationRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.repository.ModuleItemTranslationRepository;
import org.test.esdp.repository.ModuleRepository;
import org.test.esdp.repository.ModuleTranslationRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminTranslationServiceImplTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private ModuleItemRepository moduleItemRepository;
    @Mock
    private CourseTranslationRepository courseTranslationRepository;
    @Mock
    private ModuleTranslationRepository moduleTranslationRepository;
    @Mock
    private ModuleItemTranslationRepository moduleItemTranslationRepository;
    @InjectMocks
    private AdminTranslationServiceImpl service;

    private Course course;
    private Module module;
    private ModuleItem item;
    private ModuleItem hiddenItem;

    @BeforeEach
    void setUp() {
        course = Course.builder().title("Курс").description("Описание").build();
        course.setId(5L);
        module = new Module();
        module.setId(3L);
        module.setTitle("Модуль");
        module.setGoal("Цель");
        module.setCourse(course);
        course.getModules().add(module);
        item = new ModuleItem();
        item.setId(20L);
        item.setTitle("Урок");
        item.setContent("Текст");
        item.setIsActive(true);
        item.setModule(module);
        hiddenItem = new ModuleItem();
        hiddenItem.setId(21L);
        hiddenItem.setTitle("Скрытый");
        hiddenItem.setIsActive(false);
        hiddenItem.setModule(module);
        module.getItems().add(item);
        module.getItems().add(hiddenItem);
    }

    private CourseTranslation courseTranslation(String lang, String title, String description) {
        CourseTranslation translation = new CourseTranslation();
        translation.setCourse(course);
        translation.setLang(lang);
        translation.setTitle(title);
        translation.setDescription(description);
        return translation;
    }

    private ModuleTranslation moduleTranslation(String lang, String title, String goal) {
        ModuleTranslation translation = new ModuleTranslation();
        translation.setModule(module);
        translation.setLang(lang);
        translation.setTitle(title);
        translation.setGoal(goal);
        return translation;
    }

    private ModuleItemTranslation itemTranslation(ModuleItem target, String lang, String title, String content) {
        ModuleItemTranslation translation = new ModuleItemTranslation();
        translation.setItem(target);
        translation.setLang(lang);
        translation.setTitle(title);
        translation.setContent(content);
        return translation;
    }

    @Test
    void courseFormEmptyWithoutTranslation() {
        when(courseTranslationRepository.findByCourseIdAndLang(5L, "ky")).thenReturn(Optional.empty());

        CourseTranslationForm form = service.getCourseForm(5L, ContentLanguage.KY);

        assertNull(form.getTitle());
        assertNull(form.getDescription());
    }

    @Test
    void courseFormFilledFromTranslation() {
        CourseTranslation translation = courseTranslation("en", "Course", "Description");
        translation.setAudience("All");
        translation.setCertificateRules("Rules");
        when(courseTranslationRepository.findByCourseIdAndLang(5L, "en")).thenReturn(Optional.of(translation));

        CourseTranslationForm form = service.getCourseForm(5L, ContentLanguage.EN);

        assertEquals("Course", form.getTitle());
        assertEquals("Description", form.getDescription());
        assertEquals("All", form.getAudience());
        assertEquals("Rules", form.getCertificateRules());
    }

    @Test
    void saveCourseCreatesReadyTranslation() {
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(courseTranslationRepository.findByCourseIdAndLang(5L, "en")).thenReturn(Optional.empty());
        CourseTranslationForm form = new CourseTranslationForm();
        form.setTitle("  Course ");
        form.setDescription("Description");
        form.setAudience("  ");

        TranslationStatus status = service.saveCourse(5L, ContentLanguage.EN, form);

        assertEquals(TranslationStatus.READY, status);
        ArgumentCaptor<CourseTranslation> captor = ArgumentCaptor.forClass(CourseTranslation.class);
        verify(courseTranslationRepository).save(captor.capture());
        CourseTranslation saved = captor.getValue();
        assertSame(course, saved.getCourse());
        assertEquals("en", saved.getLang());
        assertEquals("Course", saved.getTitle());
        assertNull(saved.getAudience());
    }

    @Test
    void saveCourseWithMissingFieldIsPartial() {
        CourseTranslation existing = courseTranslation("ky", "Old", null);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(courseTranslationRepository.findByCourseIdAndLang(5L, "ky")).thenReturn(Optional.of(existing));
        CourseTranslationForm form = new CourseTranslationForm();
        form.setTitle("Курс KY");

        assertEquals(TranslationStatus.PARTIAL, service.saveCourse(5L, ContentLanguage.KY, form));
        verify(courseTranslationRepository).save(existing);
        assertEquals("Курс KY", existing.getTitle());
    }

    @Test
    void saveEmptyCourseDeletesTranslation() {
        CourseTranslation existing = courseTranslation("ky", "Old", null);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(courseTranslationRepository.findByCourseIdAndLang(5L, "ky")).thenReturn(Optional.of(existing));

        assertEquals(TranslationStatus.NONE, service.saveCourse(5L, ContentLanguage.KY, new CourseTranslationForm()));
        verify(courseTranslationRepository).delete(existing);
        verify(courseTranslationRepository, never()).save(any());
    }

    @Test
    void saveCourseUnknownGives404() {
        when(courseRepository.findById(9L)).thenReturn(Optional.empty());
        CourseTranslationForm form = new CourseTranslationForm();

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.saveCourse(9L, ContentLanguage.KY, form));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void courseStatusesForEveryLanguage() {
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(courseTranslationRepository.findByCourseId(5L))
                .thenReturn(List.of(courseTranslation("en", "Course", "Description")));

        Map<String, TranslationStatus> statuses = service.getCourseStatuses(5L);

        assertEquals(Map.of("ky", TranslationStatus.NONE, "en", TranslationStatus.READY), statuses);
    }

    @Test
    void moduleFormFilledFromTranslation() {
        when(moduleTranslationRepository.findByModuleIdAndLang(3L, "en"))
                .thenReturn(Optional.of(moduleTranslation("en", "Module", "Goal")));

        ModuleTranslationForm form = service.getModuleForm(3L, ContentLanguage.EN);

        assertEquals("Module", form.getTitle());
        assertEquals("Goal", form.getGoal());
    }

    @Test
    void saveModuleWithoutItemTranslationsIsPartial() {
        when(moduleRepository.findById(3L)).thenReturn(Optional.of(module));
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(moduleTranslationRepository.findByModuleIdAndLang(3L, "en")).thenReturn(Optional.empty());
        when(moduleTranslationRepository.findByModuleCourseId(5L))
                .thenReturn(List.of(moduleTranslation("en", "Module", "Goal")));
        when(moduleItemTranslationRepository.findByItemModuleCourseId(5L)).thenReturn(List.of());
        ModuleTranslationForm form = new ModuleTranslationForm();
        form.setTitle(" Module ");
        form.setGoal("Goal");

        assertEquals(TranslationStatus.PARTIAL, service.saveModule(3L, ContentLanguage.EN, form));
        ArgumentCaptor<ModuleTranslation> captor = ArgumentCaptor.forClass(ModuleTranslation.class);
        verify(moduleTranslationRepository).save(captor.capture());
        assertEquals("Module", captor.getValue().getTitle());
        assertSame(module, captor.getValue().getModule());
    }

    @Test
    void saveEmptyModuleDeletesTranslation() {
        ModuleTranslation existing = moduleTranslation("ky", "Old", null);
        when(moduleRepository.findById(3L)).thenReturn(Optional.of(module));
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(moduleTranslationRepository.findByModuleIdAndLang(3L, "ky")).thenReturn(Optional.of(existing));
        when(moduleTranslationRepository.findByModuleCourseId(5L)).thenReturn(List.of());
        when(moduleItemTranslationRepository.findByItemModuleCourseId(5L)).thenReturn(List.of());

        assertEquals(TranslationStatus.NONE, service.saveModule(3L, ContentLanguage.KY, new ModuleTranslationForm()));
        verify(moduleTranslationRepository).delete(existing);
        verify(moduleTranslationRepository, never()).save(any());
    }

    @Test
    void moduleStatusesIgnoreHiddenItems() {
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(moduleTranslationRepository.findByModuleCourseId(5L))
                .thenReturn(List.of(moduleTranslation("en", "Module", "Goal")));
        when(moduleItemTranslationRepository.findByItemModuleCourseId(5L))
                .thenReturn(List.of(itemTranslation(item, "en", "Lesson", "Text"),
                        itemTranslation(item, "ky", "Сабак", null)));

        Map<String, TranslationStatus> statuses = service.getModuleStatuses(5L).get("3");

        assertEquals(TranslationStatus.READY, statuses.get("en"));
        assertEquals(TranslationStatus.PARTIAL, statuses.get("ky"));
    }

    @Test
    void moduleStatusNoneWithoutAnyTranslation() {
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(moduleTranslationRepository.findByModuleCourseId(5L)).thenReturn(List.of());
        when(moduleItemTranslationRepository.findByItemModuleCourseId(5L)).thenReturn(List.of());

        assertEquals(Map.of("ky", TranslationStatus.NONE, "en", TranslationStatus.NONE),
                service.getModuleStatuses(5L).get("3"));
    }

    @Test
    void itemFormFilledFromTranslation() {
        ModuleItemTranslation translation = itemTranslation(item, "en", "Lesson", "Text");
        translation.setVideoUrl("https://video");
        translation.setAttachmentUrl("file.pdf");
        when(moduleItemTranslationRepository.findByItemIdAndLang(20L, "en")).thenReturn(Optional.of(translation));

        ItemTranslationForm form = service.getItemForm(20L, ContentLanguage.EN);

        assertEquals("Lesson", form.getTitle());
        assertEquals("Text", form.getContent());
        assertEquals("https://video", form.getVideoUrl());
        assertEquals("file.pdf", form.getAttachmentUrl());
    }

    @Test
    void saveItemCreatesTranslation() {
        when(moduleItemRepository.findById(20L)).thenReturn(Optional.of(item));
        when(moduleItemTranslationRepository.findByItemIdAndLang(20L, "en")).thenReturn(Optional.empty());
        ItemTranslationForm form = new ItemTranslationForm();
        form.setTitle("Lesson");
        form.setContent(" Text ");
        form.setVideoUrl(" ");

        assertEquals(TranslationStatus.READY, service.saveItem(20L, ContentLanguage.EN, form));
        ArgumentCaptor<ModuleItemTranslation> captor = ArgumentCaptor.forClass(ModuleItemTranslation.class);
        verify(moduleItemTranslationRepository).save(captor.capture());
        assertSame(item, captor.getValue().getItem());
        assertEquals("Text", captor.getValue().getContent());
        assertNull(captor.getValue().getVideoUrl());
    }

    @Test
    void saveItemWithoutContentIsPartial() {
        when(moduleItemRepository.findById(20L)).thenReturn(Optional.of(item));
        when(moduleItemTranslationRepository.findByItemIdAndLang(20L, "ky")).thenReturn(Optional.empty());
        ItemTranslationForm form = new ItemTranslationForm();
        form.setTitle("Сабак");

        assertEquals(TranslationStatus.PARTIAL, service.saveItem(20L, ContentLanguage.KY, form));
    }

    @Test
    void saveEmptyItemDeletesTranslation() {
        ModuleItemTranslation existing = itemTranslation(item, "ky", "Old", null);
        when(moduleItemRepository.findById(20L)).thenReturn(Optional.of(item));
        when(moduleItemTranslationRepository.findByItemIdAndLang(20L, "ky")).thenReturn(Optional.of(existing));

        assertEquals(TranslationStatus.NONE, service.saveItem(20L, ContentLanguage.KY, new ItemTranslationForm()));
        verify(moduleItemTranslationRepository).delete(existing);
        verify(moduleItemTranslationRepository, never()).save(any());
    }

    @Test
    void saveItemUnknownGives404() {
        when(moduleItemRepository.findById(99L)).thenReturn(Optional.empty());
        ItemTranslationForm form = new ItemTranslationForm();

        assertThrows(ResponseStatusException.class, () -> service.saveItem(99L, ContentLanguage.EN, form));
    }

    @Test
    void itemStatusesForEveryItem() {
        when(moduleRepository.findById(3L)).thenReturn(Optional.of(module));
        when(moduleItemTranslationRepository.findByItemModuleId(3L))
                .thenReturn(List.of(itemTranslation(item, "en", "Lesson", "Text")));

        Map<String, Map<String, TranslationStatus>> statuses = service.getItemStatuses(3L);

        assertEquals(TranslationStatus.READY, statuses.get("20").get("en"));
        assertEquals(TranslationStatus.NONE, statuses.get("20").get("ky"));
        assertEquals(TranslationStatus.NONE, statuses.get("21").get("en"));
    }

    @Test
    void deleteDoesNothingWhenNoTranslation() {
        when(courseTranslationRepository.findByCourseIdAndLang(5L, "en")).thenReturn(Optional.empty());
        when(moduleTranslationRepository.findByModuleIdAndLang(3L, "en")).thenReturn(Optional.empty());
        when(moduleItemTranslationRepository.findByItemIdAndLang(20L, "en")).thenReturn(Optional.empty());

        service.deleteCourse(5L, ContentLanguage.EN);
        service.deleteModule(3L, ContentLanguage.EN);
        service.deleteItem(20L, ContentLanguage.EN);

        verify(courseTranslationRepository, never()).delete(any());
        verify(moduleTranslationRepository, never()).delete(any());
        verify(moduleItemTranslationRepository, never()).delete(any());
    }
}
