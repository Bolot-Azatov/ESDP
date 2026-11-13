package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.ModuleItemRepository;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private ModuleItemRepository moduleItemRepository;

    @InjectMocks
    private CourseServiceImpl courseService;

    @Test
    void visibleItemIsReturned() {
        Course course = course(5L);
        Module module = module(course, 1L, true);
        ModuleItem item = item(module, 10L, true);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(moduleItemRepository.findById(10L)).thenReturn(Optional.of(item));

        ModuleItem result = courseService.getVisibleItem(5L, 10L);

        assertEquals(10L, result.getId());
    }

    @Test
    void hiddenItemIsNotFound() {
        Course course = course(5L);
        Module module = module(course, 1L, true);
        ModuleItem item = item(module, 10L, false);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(moduleItemRepository.findById(10L)).thenReturn(Optional.of(item));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> courseService.getVisibleItem(5L, 10L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void itemOfHiddenModuleIsNotFound() {
        Course course = course(5L);
        Module module = module(course, 1L, false);
        ModuleItem item = item(module, 10L, true);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(moduleItemRepository.findById(10L)).thenReturn(Optional.of(item));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> courseService.getVisibleItem(5L, 10L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void itemOfOtherCourseIsNotFound() {
        Course course = course(5L);
        module(course, 1L, true);
        Course otherCourse = course(6L);
        Module otherModule = module(otherCourse, 2L, true);
        ModuleItem otherItem = item(otherModule, 20L, true);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(moduleItemRepository.findById(20L)).thenReturn(Optional.of(otherItem));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> courseService.getVisibleItem(5L, 20L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    private static Course course(Long id) {
        Course course = new Course();
        course.setId(id);
        course.setModules(new ArrayList<>());
        return course;
    }

    private static Module module(Course course, Long id, boolean active) {
        Module module = new Module();
        module.setId(id);
        module.setCourse(course);
        module.setOrderIndex(1);
        module.setIsActive(active);
        module.setItems(new ArrayList<>());
        course.getModules().add(module);
        return module;
    }

    private static ModuleItem item(Module module, Long id, boolean active) {
        ModuleItem item = new ModuleItem();
        item.setId(id);
        item.setModule(module);
        item.setOrderIndex(1);
        item.setIsActive(active);
        module.getItems().add(item);
        return item;
    }
}