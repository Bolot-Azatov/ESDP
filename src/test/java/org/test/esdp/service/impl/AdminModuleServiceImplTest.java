package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.DiagnosticQuestionForm;
import org.test.esdp.dto.ModuleForm;
import org.test.esdp.dto.ModuleItemForm;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroRitual;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.repository.ModuleRepository;
import org.test.esdp.repository.NeuroRitualRepository;
import org.test.esdp.service.DiagnosticService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminModuleServiceImplTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private ModuleItemRepository moduleItemRepository;
    @Mock
    private NeuroRitualRepository neuroRitualRepository;
    @Mock
    private DiagnosticService diagnosticService;

    @InjectMocks
    private AdminModuleServiceImpl adminModuleService;

    @Test
    void toItemFormPopulatesCurrentModuleId() {
        Course course = course(1L);
        Module module = module(10L, course);
        ModuleItem item = item(100L, module, 2, "Урок");

        when(moduleItemRepository.findById(100L)).thenReturn(Optional.of(item));
        when(neuroRitualRepository.findByModuleItemId(100L)).thenReturn(Optional.empty());

        ModuleItemForm form = adminModuleService.toItemForm(100L);

        assertEquals(10L, form.getModuleId());
    }

    @Test
    void updateItemMovesToAnotherModuleOfSameCourseAndPlacesAtEnd() {
        Course course = course(1L);
        Module oldModule = module(10L, course);
        Module newModule = module(20L, course);
        ModuleItem item = item(100L, oldModule, 2, "Урок");

        ModuleItemForm form = itemForm(20L, 2, "Урок");

        when(moduleItemRepository.findById(100L)).thenReturn(Optional.of(item));
        when(moduleRepository.findById(20L)).thenReturn(Optional.of(newModule));
        when(moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(20L))
                .thenReturn(List.of(item(201L, newModule, 1, "А"), item(202L, newModule, 4, "Б")));

        ModuleItem updated = adminModuleService.updateItem(100L, form);

        assertSame(newModule, updated.getModule());
        assertEquals(5, updated.getOrderIndex());
        verify(moduleItemRepository).save(item);
    }

    @Test
    void updateItemForbidsMovingToModuleOfAnotherCourse() {
        Course course1 = course(1L);
        Course course2 = course(2L);
        Module oldModule = module(10L, course1);
        Module foreignModule = module(30L, course2);
        ModuleItem item = item(100L, oldModule, 2, "Исходное название");

        ModuleItemForm form = itemForm(30L, 1, "Новое название");

        when(moduleItemRepository.findById(100L)).thenReturn(Optional.of(item));
        when(moduleRepository.findById(30L)).thenReturn(Optional.of(foreignModule));

        assertThrows(IllegalArgumentException.class, () -> adminModuleService.updateItem(100L, form));

        assertSame(oldModule, item.getModule());
        assertEquals("Исходное название", item.getTitle());
        assertEquals(2, item.getOrderIndex());
        verify(moduleItemRepository, never()).save(any());
    }

    @Test
    void updateItemWithoutModuleChangeKeepsFormOrderIndex() {
        Course course = course(1L);
        Module module = module(10L, course);
        ModuleItem item = item(100L, module, 2, "Урок");

        ModuleItemForm form = itemForm(10L, 7, "Обновлённый урок");

        when(moduleItemRepository.findById(100L)).thenReturn(Optional.of(item));

        ModuleItem updated = adminModuleService.updateItem(100L, form);

        assertSame(module, updated.getModule());
        assertEquals(7, updated.getOrderIndex());
        verify(moduleRepository, never()).findById(any());
        verify(moduleItemRepository, never()).findByModuleIdOrderByOrderIndexAscIdAsc(any());
        verify(moduleItemRepository).save(item);
    }

    @Test
    void unknownCourseModuleOrItemGives404() {
        when(courseRepository.findById(9L)).thenReturn(Optional.empty());
        when(moduleRepository.findById(9L)).thenReturn(Optional.empty());
        when(moduleItemRepository.findById(9L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> adminModuleService.getCourse(9L)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> adminModuleService.getModule(9L)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> adminModuleService.getItem(9L)).getStatusCode());
    }

    @Test
    void nextNumbersAreAfterLast() {
        Course course = course(1L);
        Module first = module(10L, course);
        first.setOrderIndex(3);
        Module second = module(11L, course);
        second.setOrderIndex(1);
        when(moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(1L)).thenReturn(List.of(first, second));
        when(moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(10L))
                .thenReturn(List.of(item(1L, first, 2, "А"), item(2L, first, 6, "Б")));
        when(moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(11L)).thenReturn(List.of());

        assertEquals(4, adminModuleService.nextModuleNumber(1L));
        assertEquals(7, adminModuleService.nextItemNumber(10L));
        assertEquals(1, adminModuleService.nextItemNumber(11L));
    }

    @Test
    void createModuleTrimsFields() {
        Course course = course(1L);
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(moduleRepository.save(any(Module.class))).then(returnsFirstArg());
        ModuleForm form = new ModuleForm();
        form.setTitle("  Модуль  ");
        form.setGoal(" ");
        form.setOrderIndex(2);

        Module module = adminModuleService.createModule(1L, form);

        assertSame(course, module.getCourse());
        assertEquals("Модуль", module.getTitle());
        assertNull(module.getGoal());
        assertEquals(2, module.getOrderIndex());
    }

    @Test
    void createModuleInUnknownCourseDoesNotSave() {
        when(courseRepository.findById(9L)).thenReturn(Optional.empty());
        ModuleForm form = new ModuleForm();
        form.setTitle("Модуль");

        assertThrows(ResponseStatusException.class, () -> adminModuleService.createModule(9L, form));
        verify(moduleRepository, never()).save(any());
    }

    @Test
    void moduleFormAndUpdate() {
        Module module = module(10L, course(1L));
        module.setTitle("Старый");
        module.setGoal("Цель");
        module.setOrderIndex(1);
        when(moduleRepository.findById(10L)).thenReturn(Optional.of(module));

        ModuleForm form = adminModuleService.toModuleForm(10L);
        assertEquals("Старый", form.getTitle());
        assertEquals("Цель", form.getGoal());
        assertEquals(1, form.getOrderIndex());

        form.setTitle(" Новый ");
        form.setGoal(" Новая цель ");
        adminModuleService.updateModule(10L, form);

        assertEquals("Новый", module.getTitle());
        assertEquals("Новая цель", module.getGoal());
        verify(moduleRepository).save(module);
    }

    @Test
    void toggleModuleAndItem() {
        Module module = module(10L, course(1L));
        module.setIsActive(true);
        ModuleItem item = item(100L, module, 1, "Урок");
        item.setIsActive(false);
        when(moduleRepository.findById(10L)).thenReturn(Optional.of(module));
        when(moduleItemRepository.findById(100L)).thenReturn(Optional.of(item));

        assertFalse(adminModuleService.toggleModule(10L).getIsActive());
        assertTrue(adminModuleService.toggleItem(100L).getIsActive());
        verify(moduleRepository).save(module);
        verify(moduleItemRepository).save(item);
    }

    @Test
    void createRitualItemSavesRitualWithDefaults() {
        Module module = module(10L, course(1L));
        when(moduleRepository.findById(10L)).thenReturn(Optional.of(module));
        when(moduleItemRepository.save(any(ModuleItem.class))).then(returnsFirstArg());
        when(neuroRitualRepository.findByModuleItemId(any())).thenReturn(Optional.empty());
        ModuleItemForm form = itemForm(10L, 1, " Дыхание ");
        form.setItemType(ModuleItem.ItemType.NEURO_RITUAL);
        form.setRitualFrequencyPerWeek(null);
        form.setRitualTitle(" ");
        form.setRitualInstructions(" Дышать ");
        form.setVideoUrl(" ");

        ModuleItem item = adminModuleService.createItem(10L, form);

        assertEquals("Дыхание", item.getTitle());
        assertNull(item.getVideoUrl());
        ArgumentCaptor<NeuroRitual> captor = ArgumentCaptor.forClass(NeuroRitual.class);
        verify(neuroRitualRepository).save(captor.capture());
        assertEquals("Дыхание", captor.getValue().getTitle());
        assertEquals("Дышать", captor.getValue().getInstructions());
        assertEquals(7, captor.getValue().getTargetFrequencyPerWeek());
        verifyNoInteractions(diagnosticService);
    }

    @Test
    void ritualWithWrongFrequencyIsNotSaved() {
        Module module = module(10L, course(1L));
        when(moduleRepository.findById(10L)).thenReturn(Optional.of(module));
        when(moduleItemRepository.save(any(ModuleItem.class))).then(returnsFirstArg());
        ModuleItemForm form = itemForm(10L, 1, "Ритуал");
        form.setItemType(ModuleItem.ItemType.NEURO_RITUAL);
        form.setRitualFrequencyPerWeek(8);

        adminModuleService.createItem(10L, form);

        verify(neuroRitualRepository, never()).save(any());
    }

    @Test
    void updateRitualItemChangesExistingRitual() {
        Module module = module(10L, course(1L));
        ModuleItem item = item(100L, module, 1, "Ритуал");
        NeuroRitual ritual = NeuroRitual.builder().moduleItem(item).title("Старый").targetFrequencyPerWeek(7).build();
        when(moduleItemRepository.findById(100L)).thenReturn(Optional.of(item));
        when(neuroRitualRepository.findByModuleItemId(100L)).thenReturn(Optional.of(ritual));
        ModuleItemForm form = itemForm(10L, 1, "Ритуал");
        form.setItemType(ModuleItem.ItemType.NEURO_RITUAL);
        form.setRitualTitle("Новый");
        form.setRitualFrequencyPerWeek(3);

        adminModuleService.updateItem(100L, form);

        verify(neuroRitualRepository).save(ritual);
        assertEquals("Новый", ritual.getTitle());
        assertEquals(3, ritual.getTargetFrequencyPerWeek());
    }

    @Test
    void diagnosticItemSavesQuestions() {
        Module module = module(10L, course(1L));
        when(moduleRepository.findById(10L)).thenReturn(Optional.of(module));
        when(moduleItemRepository.save(any(ModuleItem.class))).then(returnsFirstArg());
        ModuleItemForm form = itemForm(10L, 1, "Диагностика");
        form.setItemType(ModuleItem.ItemType.DIAGNOSTIC);
        List<DiagnosticQuestionForm> questions = List.of(new DiagnosticQuestionForm());
        form.setDiagnosticQuestions(questions);

        ModuleItem item = adminModuleService.createItem(10L, form);

        verify(diagnosticService).saveQuestions(item, questions);
        verify(neuroRitualRepository, never()).save(any());
    }

    @Test
    void toItemFormReadsRitualAndDiagnostic() {
        Module module = module(10L, course(1L));
        ModuleItem ritualItem = item(100L, module, 1, "Ритуал");
        NeuroRitual ritual = NeuroRitual.builder().title("Дыхание").instructions("Дышать").targetFrequencyPerWeek(5).build();
        ModuleItem diagnosticItem = item(101L, module, 2, "Тест");
        diagnosticItem.setItemType(ModuleItem.ItemType.DIAGNOSTIC);
        List<DiagnosticQuestionForm> questions = List.of(new DiagnosticQuestionForm());
        when(moduleItemRepository.findById(100L)).thenReturn(Optional.of(ritualItem));
        when(moduleItemRepository.findById(101L)).thenReturn(Optional.of(diagnosticItem));
        when(neuroRitualRepository.findByModuleItemId(100L)).thenReturn(Optional.of(ritual));
        when(neuroRitualRepository.findByModuleItemId(101L)).thenReturn(Optional.empty());
        when(diagnosticService.toForms(101L)).thenReturn(questions);

        ModuleItemForm ritualForm = adminModuleService.toItemForm(100L);
        ModuleItemForm diagnosticForm = adminModuleService.toItemForm(101L);

        assertEquals("Дыхание", ritualForm.getRitualTitle());
        assertEquals("Дышать", ritualForm.getRitualInstructions());
        assertEquals(5, ritualForm.getRitualFrequencyPerWeek());
        assertEquals(7, diagnosticForm.getRitualFrequencyPerWeek());
        assertSame(questions, diagnosticForm.getDiagnosticQuestions());
    }

    @Test
    void listsComeFromRepositories() {
        List<Module> modules = List.of(module(10L, course(1L)));
        List<ModuleItem> items = List.of(item(100L, modules.get(0), 1, "Урок"));
        when(moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(1L)).thenReturn(modules);
        when(moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(10L)).thenReturn(items);

        assertSame(modules, adminModuleService.getModules(1L));
        assertSame(items, adminModuleService.getItems(10L));
    }

    @Test
    void moveModuleSwapsOrderWithNeighbor() {
        Course course = course(1L);
        Module first = module(10L, course);
        first.setOrderIndex(1);
        Module second = module(20L, course);
        second.setOrderIndex(2);

        when(moduleRepository.findById(20L)).thenReturn(Optional.of(second));
        when(moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(1L)).thenReturn(List.of(first, second));

        adminModuleService.moveModule(20L, true);

        assertEquals(1, second.getOrderIndex());
        assertEquals(2, first.getOrderIndex());
        verify(moduleRepository).save(second);
        verify(moduleRepository).save(first);
    }

    @Test
    void moveModuleFirstUpDoesNothing() {
        Course course = course(1L);
        Module first = module(10L, course);
        first.setOrderIndex(1);
        Module second = module(20L, course);
        second.setOrderIndex(2);

        when(moduleRepository.findById(10L)).thenReturn(Optional.of(first));
        when(moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(1L)).thenReturn(List.of(first, second));

        adminModuleService.moveModule(10L, true);

        assertEquals(1, first.getOrderIndex());
        verify(moduleRepository, never()).save(any());
        verify(moduleRepository, never()).saveAll(any());
    }

    @Test
    void moveModuleWithEqualOrderIndexesRenumbersList() {
        Course course = course(1L);
        Module first = module(10L, course);
        first.setOrderIndex(1);
        Module second = module(20L, course);
        second.setOrderIndex(1);

        when(moduleRepository.findById(10L)).thenReturn(Optional.of(first));
        when(moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(1L))
                .thenReturn(new java.util.ArrayList<>(List.of(first, second)));

        adminModuleService.moveModule(10L, false);

        assertEquals(1, second.getOrderIndex());
        assertEquals(2, first.getOrderIndex());
        verify(moduleRepository).saveAll(any());
    }

    @Test
    void moveItemSwapsOrderWithNeighbor() {
        Course course = course(1L);
        Module module = module(10L, course);
        ModuleItem first = item(100L, module, 1, "А");
        ModuleItem second = item(200L, module, 3, "Б");

        when(moduleItemRepository.findById(100L)).thenReturn(Optional.of(first));
        when(moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(10L)).thenReturn(List.of(first, second));

        adminModuleService.moveItem(100L, false);

        assertEquals(3, first.getOrderIndex());
        assertEquals(1, second.getOrderIndex());
        verify(moduleItemRepository).save(first);
        verify(moduleItemRepository).save(second);
    }

    @Test
    void moveItemLastDownDoesNothing() {
        Course course = course(1L);
        Module module = module(10L, course);
        ModuleItem first = item(100L, module, 1, "А");
        ModuleItem second = item(200L, module, 2, "Б");

        when(moduleItemRepository.findById(200L)).thenReturn(Optional.of(second));
        when(moduleItemRepository.findByModuleIdOrderByOrderIndexAscIdAsc(10L)).thenReturn(List.of(first, second));

        adminModuleService.moveItem(200L, false);

        assertEquals(2, second.getOrderIndex());
        verify(moduleItemRepository, never()).save(any());
        verify(moduleItemRepository, never()).saveAll(any());
    }

    private static Course course(Long id) {
        Course course = new Course();
        course.setId(id);
        return course;
    }

    private static Module module(Long id, Course course) {
        Module module = new Module();
        module.setId(id);
        module.setCourse(course);
        return module;
    }

    private static ModuleItem item(Long id, Module module, int orderIndex, String title) {
        ModuleItem item = ModuleItem.builder()
                .module(module)
                .title(title)
                .itemType(ModuleItem.ItemType.THEORY)
                .orderIndex(orderIndex)
                .build();
        item.setId(id);
        return item;
    }

    private static ModuleItemForm itemForm(Long moduleId, int orderIndex, String title) {
        ModuleItemForm form = new ModuleItemForm();
        form.setModuleId(moduleId);
        form.setOrderIndex(orderIndex);
        form.setTitle(title);
        form.setItemType(ModuleItem.ItemType.THEORY);
        form.setIsMandatory(true);
        form.setIsActive(true);
        return form;
    }
}