package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseForm;
import org.test.esdp.model.Category;
import org.test.esdp.model.Course;
import org.test.esdp.repository.CategoryRepository;
import org.test.esdp.repository.CourseRepository;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminCourseServiceImplTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @InjectMocks
    private AdminCourseServiceImpl service;

    private Category category() {
        Category category = new Category();
        category.setId(2L);
        category.setTitle("Мозг");
        return category;
    }

    private CourseForm form() {
        CourseForm form = new CourseForm();
        form.setCategoryId(2L);
        form.setTitle("  Нейро\tфитнес   для  мозга ");
        form.setDescription("  Описание ");
        form.setCoverUrl(" ");
        form.setPrice(new BigDecimal("5000"));
        form.setCurrency("KGS");
        form.setAccessDurationDays(90);
        form.setIsPublished(null);
        form.setSortOrder(null);
        form.setAudience(" Всем ");
        form.setProblems(null);
        form.setResults("Результат");
        form.setFormatInfo("Онлайн");
        form.setDurationInfo("4 недели");
        form.setMaterialsInfo("PDF");
        form.setCuratorInfo("Куратор");
        form.setCertificateRules("Пройти все уроки");
        return form;
    }

    @Test
    void toFormCopiesAllFields() {
        Course course = Course.builder().category(category()).title("Курс").description("Описание")
                .coverUrl("/c.png").price(BigDecimal.TEN).currency("USD").accessDurationDays(30)
                .isPublished(true).sortOrder(4).audience("Всем").problems("Стресс").results("Фокус")
                .formatInfo("Онлайн").durationInfo("Месяц").materialsInfo("PDF").curatorInfo("Да")
                .certificateRules("Тест").build();
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));

        CourseForm form = service.toForm(5L);

        assertEquals(2L, form.getCategoryId());
        assertEquals("Курс", form.getTitle());
        assertEquals("Описание", form.getDescription());
        assertEquals("/c.png", form.getCoverUrl());
        assertEquals(BigDecimal.TEN, form.getPrice());
        assertEquals("USD", form.getCurrency());
        assertEquals(30, form.getAccessDurationDays());
        assertTrue(form.getIsPublished());
        assertEquals(4, form.getSortOrder());
        assertEquals("Всем", form.getAudience());
        assertEquals("Стресс", form.getProblems());
        assertEquals("Фокус", form.getResults());
        assertEquals("Онлайн", form.getFormatInfo());
        assertEquals("Месяц", form.getDurationInfo());
        assertEquals("PDF", form.getMaterialsInfo());
        assertEquals("Да", form.getCuratorInfo());
        assertEquals("Тест", form.getCertificateRules());
    }

    @Test
    void unknownCourseGives404() {
        when(courseRepository.findById(9L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.toForm(9L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void negativePageBecomesFirst() {
        Page<Course> courses = new PageImpl<>(List.of(new Course()), PageRequest.of(0, 10), 1);
        when(courseRepository.findAll(any(Pageable.class))).thenReturn(courses);

        assertSame(courses, service.getCourses(-2, 10));
        verify(courseRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void tooBigPageGoesToLastPage() {
        Page<Course> tooFar = new PageImpl<>(Collections.emptyList(), PageRequest.of(7, 10), 12);
        Page<Course> last = new PageImpl<>(List.of(new Course()), PageRequest.of(1, 10), 12);
        when(courseRepository.findAll(any(Pageable.class))).thenReturn(tooFar, last);

        assertSame(last, service.getCourses(7, 10));
    }

    @Test
    void createNormalizesTitleAndEmptyFields() {
        Category category = category();
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));

        Course course = service.create(form());

        verify(courseRepository).save(course);
        assertSame(category, course.getCategory());
        assertEquals("Нейро фитнес для мозга", course.getTitle());
        assertEquals("Описание", course.getDescription());
        assertNull(course.getCoverUrl());
        assertEquals("Всем", course.getAudience());
        assertNull(course.getProblems());
        assertEquals(new BigDecimal("5000"), course.getPrice());
        assertEquals(90, course.getAccessDurationDays());
        assertFalse(course.getIsPublished());
        assertEquals(0, course.getSortOrder());
        assertEquals("Пройти все уроки", course.getCertificateRules());
    }

    @Test
    void unknownCurrencyGives400() {
        CourseForm form = form();
        form.setCurrency("EUR");

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.create(form));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(courseRepository, never()).save(any());
    }

    @Test
    void unknownCategoryGives404() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.empty());
        CourseForm form = form();

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.create(form));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(courseRepository, never()).save(any());
    }

    @Test
    void updateChangesExistingCourse() {
        Course course = Course.builder().title("Старый").build();
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category()));
        CourseForm form = form();
        form.setIsPublished(true);
        form.setSortOrder(3);

        service.update(5L, form);

        verify(courseRepository).save(course);
        assertEquals("Нейро фитнес для мозга", course.getTitle());
        assertTrue(course.getIsPublished());
        assertEquals(3, course.getSortOrder());
    }

    @Test
    void togglePublishSwitchesState() {
        Course course = Course.builder().title("Курс").isPublished(true).build();
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));

        service.togglePublish(5L);
        assertFalse(course.getIsPublished());

        service.togglePublish(5L);
        assertTrue(course.getIsPublished());
        verify(courseRepository, times(2)).save(course);
    }

    @Test
    void categoriesAndCurrencies() {
        List<Category> categories = List.of(category());
        when(categoryRepository.findAllByOrderBySortOrderAsc()).thenReturn(categories);

        assertSame(categories, service.getCategories());
        assertEquals(List.of("KGS", "RUB", "USD"), service.getCurrencies());
    }
}
