package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseText;
import org.test.esdp.dto.DirectionView;
import org.test.esdp.model.Category;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.CategoryRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.service.ContentTranslationService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private ModuleItemRepository moduleItemRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ContentTranslationService contentTranslationService;

    @InjectMocks
    private CourseServiceImpl courseService;

    @Test
    void searchFindsCourseByTranslatedTitle() {
        Course sleep = course(1L);
        Course stress = course(2L);
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of(sleep, stress));
        when(contentTranslationService.getCourseTexts(any(), eq(ContentLanguage.EN))).thenReturn(Map.of(
                1L, text("Sleep and recovery"),
                2L, text("Stress")
        ));

        Page<Course> result = courseService.searchPublished(null, " SLEEP ", "order", ContentLanguage.EN, 0);

        assertEquals(List.of(sleep), result.getContent());
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void searchFindsCourseByActiveModuleTitle() {
        Course withModule = course(1L);
        Module active = module(withModule, 10L, true);
        active.setTitle("Внимание и концентрация");
        Course withHidden = course(2L);
        Module hidden = module(withHidden, 20L, false);
        hidden.setTitle("Внимание");
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of(withModule, withHidden));
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of());

        Page<Course> result = courseService.searchPublished(null, "внимание", "order", ContentLanguage.RU, 0);

        assertEquals(List.of(withModule), result.getContent());
    }

    @Test
    void searchKeepsOnlyDirectionCourses() {
        Course recovery = course(1L);
        recovery.setCategory(category(1L, "recovery"));
        Course wellness = course(2L);
        wellness.setCategory(category(2L, "wellness"));
        when(categoryRepository.existsByCode("wellness")).thenReturn(true);
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of(recovery, wellness));

        Page<Course> result = courseService.searchPublished("wellness", "", "order", ContentLanguage.RU, 0);

        assertEquals(List.of(wellness), result.getContent());
    }

    @Test
    void searchSortsByPriceAndModules() {
        Course cheap = course(1L);
        cheap.setPrice(new BigDecimal("1000"));
        cheap.setSortOrder(1);
        Course expensive = course(2L);
        expensive.setPrice(new BigDecimal("5000"));
        expensive.setSortOrder(2);
        module(expensive, 10L, true);
        module(expensive, 11L, true);
        module(cheap, 12L, true);
        module(cheap, 13L, false);
        module(cheap, 14L, false);
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of(cheap, expensive));

        assertEquals(List.of(expensive, cheap),
                courseService.searchPublished(null, null, "price-desc", ContentLanguage.RU, 0).getContent());
        assertEquals(List.of(cheap, expensive),
                courseService.searchPublished(null, null, "price-asc", ContentLanguage.RU, 0).getContent());
        assertEquals(List.of(expensive, cheap),
                courseService.searchPublished(null, null, "modules", ContentLanguage.RU, 0).getContent());
        assertEquals(List.of(cheap, expensive),
                courseService.searchPublished(null, null, "order", ContentLanguage.RU, 0).getContent());
    }

    @Test
    void searchMovesTooBigPageToLastPage() {
        List<Course> courses = new ArrayList<>();
        for (long id = 1; id <= 13; id++) {
            courses.add(course(id));
        }
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(courses);

        Page<Course> result = courseService.searchPublished(null, "", "order", ContentLanguage.RU, 9);

        assertEquals(1, result.getNumber());
        assertEquals(1, result.getContent().size());
        assertEquals(13, result.getTotalElements());
    }

    @Test
    void commonAccessDaysWhenAllCoursesAreSame() {
        Course first = course(1L);
        first.setAccessDurationDays(180);
        Course second = course(2L);
        second.setAccessDurationDays(180);
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of(first, second));

        assertEquals(180, courseService.getCommonAccessDays());
    }

    @Test
    void noCommonAccessDaysWhenCoursesDiffer() {
        Course first = course(1L);
        first.setAccessDurationDays(180);
        Course second = course(2L);
        second.setAccessDurationDays(90);
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of(first, second));

        assertNull(courseService.getCommonAccessDays());
    }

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

    @Test
    void directionsGoInSortOrderWithTheirCourses() {
        Category recovery = category(1L, "recovery");
        Category wellness = category(2L, "wellness");
        Category development = category(3L, "development");
        Course first = course(5L);
        first.setCategory(recovery);
        Course second = course(6L);
        second.setCategory(development);
        when(categoryRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(recovery, wellness, development));
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of(first, second));

        List<DirectionView> directions = courseService.getDirections();

        assertEquals(3, directions.size());
        assertEquals("recovery", directions.get(0).code());
        assertEquals(List.of(first), directions.get(0).courses());
        assertEquals("wellness", directions.get(1).code());
        assertTrue(directions.get(1).courses().isEmpty());
        assertEquals("development", directions.get(2).code());
        assertEquals(List.of(second), directions.get(2).courses());
    }

    @Test
    void directionsUseOnlyPublishedCourses() {
        Category recovery = category(1L, "recovery");
        when(categoryRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(recovery));
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc()).thenReturn(List.of());

        List<DirectionView> directions = courseService.getDirections();

        assertEquals(1, directions.size());
        assertTrue(directions.get(0).courses().isEmpty());
    }

    @Test
    void unknownDirectionIsNotDirection() {
        when(categoryRepository.existsByCode("space")).thenReturn(false);

        assertFalse(courseService.isDirection("space"));
        assertFalse(courseService.isDirection(""));
        assertFalse(courseService.isDirection(null));
    }

    @Test
    void directionPageUsesDirectionCourses() {
        Page<Course> page = new PageImpl<>(List.of(course(5L)));
        when(categoryRepository.existsByCode("recovery")).thenReturn(true);
        when(courseRepository.findByIsPublishedTrueAndCategoryCodeOrderBySortOrderAsc(eq("recovery"), any(Pageable.class)))
                .thenReturn(page);

        Page<Course> result = courseService.findPublishedPage("recovery", 0);

        assertSame(page, result);
    }

    @Test
    void unknownDirectionPageShowsAllCourses() {
        Page<Course> page = new PageImpl<>(List.of(course(5L)));
        when(categoryRepository.existsByCode("space")).thenReturn(false);
        when(courseRepository.findByIsPublishedTrueOrderBySortOrderAsc(any(Pageable.class))).thenReturn(page);

        Page<Course> result = courseService.findPublishedPage("space", 0);

        assertSame(page, result);
    }

    private static CourseText text(String title) {
        return new CourseText(title, null, null, null, null, null, null, null, null, null);
    }

    private static Category category(Long id, String code) {
        Category category = new Category();
        category.setId(id);
        category.setCode(code);
        category.setTitle(code);
        return category;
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