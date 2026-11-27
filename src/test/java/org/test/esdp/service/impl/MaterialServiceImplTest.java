package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.StudentMaterialView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaterialServiceImplTest {

    @Mock
    private AccessService accessService;
    @InjectMocks
    private MaterialServiceImpl service;

    private final User user = new User();

    private Course course(Long id, String title, Integer sortOrder) {
        Course course = Course.builder().title(title).sortOrder(sortOrder).build();
        course.setId(id);
        return course;
    }

    private Module module(Course course, String title, boolean active) {
        Module module = new Module();
        module.setTitle(title);
        module.setIsActive(active);
        module.setCourse(course);
        course.getModules().add(module);
        return module;
    }

    private ModuleItem item(Module module, Long id, ModuleItem.ItemType type, boolean active, String file) {
        ModuleItem item = new ModuleItem();
        item.setId(id);
        item.setTitle("Материал " + id);
        item.setItemType(type);
        item.setIsActive(active);
        item.setAttachmentUrl(file);
        item.setModule(module);
        module.getItems().add(item);
        return item;
    }

    private Enrollment enrollment(Course course) {
        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        return enrollment;
    }

    @Test
    void returnsOnlyActivePdfMaterials() {
        Course course = course(1L, "Курс", 1);
        Module active = module(course, "Модуль 1", true);
        Module hidden = module(course, "Модуль 2", false);
        item(active, 10L, ModuleItem.ItemType.MATERIAL_PDF, true, " notes.pdf ");
        item(active, 11L, ModuleItem.ItemType.THEORY, true, "theory.pdf");
        item(active, 12L, ModuleItem.ItemType.MATERIAL_PDF, false, "off.pdf");
        item(active, 13L, ModuleItem.ItemType.MATERIAL_PDF, true, " ");
        item(active, 14L, ModuleItem.ItemType.MATERIAL_PDF, true, null);
        item(hidden, 15L, ModuleItem.ItemType.MATERIAL_PDF, true, "hidden.pdf");
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(enrollment(course)));

        List<StudentMaterialView> materials = service.getMaterialsForUser(user);

        assertEquals(1, materials.size());
        StudentMaterialView view = materials.get(0);
        assertEquals(10L, view.getItemId());
        assertEquals("Материал 10", view.getItemTitle());
        assertEquals("Курс", view.getCourseTitle());
        assertEquals("Модуль 1", view.getModuleTitle());
        assertEquals("notes.pdf", view.getFileName());
        assertEquals("/materials/10", view.getDownloadUrl());
    }

    @Test
    void sortsCoursesAndSkipsDuplicates() {
        Course second = course(2L, "Второй", 5);
        Course first = course(1L, "Первый", null);
        item(module(second, "М2", true), 20L, ModuleItem.ItemType.MATERIAL_PDF, true, "b.pdf");
        Module shared = module(first, "М1", true);
        item(shared, 10L, ModuleItem.ItemType.MATERIAL_PDF, true, "a.pdf");
        second.getModules().get(0).getItems().add(shared.getItems().get(0));
        when(accessService.getActiveEnrollments(user))
                .thenReturn(List.of(enrollment(second), enrollment(first), enrollment(second)));

        List<StudentMaterialView> materials = service.getMaterialsForUser(user);

        assertEquals(2, materials.size());
        assertEquals("Первый", materials.get(0).getCourseTitle());
        assertEquals(10L, materials.get(0).getItemId());
        assertEquals(20L, materials.get(1).getItemId());
    }

    @Test
    void noEnrollmentsGivesEmptyList() {
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of());

        assertTrue(service.getMaterialsForUser(user).isEmpty());
    }
}
