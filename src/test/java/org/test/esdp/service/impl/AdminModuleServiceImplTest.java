package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.ModuleItemForm;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.repository.ModuleRepository;
import org.test.esdp.repository.NeuroRitualRepository;
import org.test.esdp.service.DiagnosticService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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