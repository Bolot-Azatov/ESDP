package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseForm;
import org.test.esdp.model.Category;
import org.test.esdp.model.Course;
import org.test.esdp.repository.CategoryRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.service.AdminCourseService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminCourseServiceImpl implements AdminCourseService {

    private static final List<String> CURRENCIES = List.of("KGS", "RUB", "USD");

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public CourseForm toForm(Long courseId) {
        Course course = findCourse(courseId);

        CourseForm form = new CourseForm();
        form.setCategoryId(course.getCategory().getId());
        form.setTitle(course.getTitle());
        form.setDescription(course.getDescription());
        form.setCoverUrl(course.getCoverUrl());
        form.setPrice(course.getPrice());
        form.setCurrency(course.getCurrency());
        form.setAccessDurationDays(course.getAccessDurationDays());
        form.setIsPublished(course.getIsPublished());
        form.setSortOrder(course.getSortOrder());
        form.setAudience(course.getAudience());
        form.setProblems(course.getProblems());
        form.setResults(course.getResults());
        form.setFormatInfo(course.getFormatInfo());
        form.setDurationInfo(course.getDurationInfo());
        form.setMaterialsInfo(course.getMaterialsInfo());
        form.setCuratorInfo(course.getCuratorInfo());
        form.setCertificateRules(course.getCertificateRules());
        return form;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Course> getCourses(int page, int size) {
        if (page < 0) {
            page = 0;
        }

        Page<Course> courses = courseRepository.findAll(PageRequest.of(page, size, Sort.by("sortOrder").ascending()));

        if (courses.getTotalPages() > 0 && page >= courses.getTotalPages()) {
            page = courses.getTotalPages() - 1;
            courses = courseRepository.findAll(PageRequest.of(page, size, Sort.by("sortOrder").ascending()));
        }

        return courses;
    }

    @Override
    @Transactional
    public Course create(CourseForm form) {
        Course course = new Course();
        fillCourse(course, form);
        courseRepository.save(course);
        log.info("Создан курс id={} «{}»", course.getId(), course.getTitle());
        return course;
    }

    @Override
    @Transactional
    public void update(Long courseId, CourseForm form) {
        Course course = findCourse(courseId);
        fillCourse(course, form);
        courseRepository.save(course);
        log.info("Изменён курс id={} «{}»", course.getId(), course.getTitle());
    }

    @Override
    @Transactional
    public void togglePublish(Long courseId) {
        Course course = findCourse(courseId);

        boolean published = Boolean.TRUE.equals(course.getIsPublished());
        course.setIsPublished(!published);
        courseRepository.save(course);
        log.info("Курс id={} теперь {}", courseId, published ? "черновик" : "опубликован");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc();
    }

    @Override
    public List<String> getCurrencies() {
        return CURRENCIES;
    }

    private void fillCourse(Course course, CourseForm form) {
        if (!CURRENCIES.contains(form.getCurrency())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неизвестная валюта");
        }

        course.setCategory(findCategory(form.getCategoryId()));
        course.setTitle(normalizeTitle(form.getTitle()));
        course.setDescription(emptyToNull(form.getDescription()));
        course.setCoverUrl(emptyToNull(form.getCoverUrl()));
        course.setPrice(form.getPrice());
        course.setCurrency(form.getCurrency());
        course.setAccessDurationDays(form.getAccessDurationDays());
        course.setIsPublished(Boolean.TRUE.equals(form.getIsPublished()));

        if (form.getSortOrder() == null) {
            course.setSortOrder(0);
        } else {
            course.setSortOrder(form.getSortOrder());
        }

        course.setAudience(emptyToNull(form.getAudience()));
        course.setProblems(emptyToNull(form.getProblems()));
        course.setResults(emptyToNull(form.getResults()));
        course.setFormatInfo(emptyToNull(form.getFormatInfo()));
        course.setDurationInfo(emptyToNull(form.getDurationInfo()));
        course.setMaterialsInfo(emptyToNull(form.getMaterialsInfo()));
        course.setCuratorInfo(emptyToNull(form.getCuratorInfo()));
        course.setCertificateRules(emptyToNull(form.getCertificateRules()));
    }

    private Course findCourse(Long courseId) {
        Optional<Course> course = courseRepository.findById(courseId);
        if (course.isEmpty()) {
            log.info("Курс с id-{} не найден", courseId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Курс не найден");
        }
        return course.get();
    }

    private Category findCategory(Long categoryId) {
        Optional<Category> category = categoryRepository.findById(categoryId);
        if (category.isEmpty()) {
            log.info("Категория с id-{} не найдена", categoryId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Категория не найдена");
        }
        return category.get();
    }

    private String normalizeTitle(String title) {
        String result = title.replace("\t", " ").trim();
        while (result.contains("  ")) {
            result = result.replace("  ", " ");
        }
        return result;
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}