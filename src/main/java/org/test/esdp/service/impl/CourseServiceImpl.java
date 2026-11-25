package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.DirectionView;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.CategoryRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.service.CourseService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final ModuleItemRepository moduleItemRepository;
    private static final int CATALOG_PAGE_SIZE = 12;
    private static final Set<String> COURSE_DIRECTIONS =
            Set.of("recovery", "wellness", "development");

    @Override
    @Transactional(readOnly = true)
    public CourseStructure getStructure(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Курс не найден"
                ));

        List<Module> modules = course.getModules().stream()
                .filter(module -> Boolean.TRUE.equals(module.getIsActive()))
                .sorted(Comparator.comparing(Module::getOrderIndex))
                .toList();

        List<ModuleView> moduleViews = new ArrayList<>();

        int number = 1;

        for (Module module : modules) {

            List<ModuleItem> items = module.getItems().stream()
                    .filter(item -> Boolean.TRUE.equals(item.getIsActive()))
                    .sorted(Comparator.comparing(ModuleItem::getOrderIndex))
                    .toList();

            ModuleView moduleView =
                    new ModuleView(module, items, number);

            moduleViews.add(moduleView);

            number++;
        }

        return new CourseStructure(course, moduleViews);
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleItem getItem(Long itemId) {

        return moduleItemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Учебный элемент не найден"
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleItem getVisibleItem(Long courseId, Long itemId) {
        CourseStructure structure = getStructure(courseId);
        ModuleItem item = getItem(itemId);

        if (structure.moduleOf(item) == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Урок не найден в этом курсе"
            );
        }

        return item;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> findAllForAdmin() {
        return courseRepository.findAll(
                Sort.by("sortOrder", "title")
        );
    }

    @Transactional(readOnly = true)
    @Override
    public Course getByIdForAdmin(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Курс не найден"
                ));
    }


    @Override
    @Transactional(readOnly = true)
    public Page<Course> findPublishedPage(int requestedPage) {
        return publishedPage(
                requestedPage,
                courseRepository::findByIsPublishedTrueOrderBySortOrderAsc
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Course> findPublishedPageByDirection(int requestedPage, String code) {
        return publishedPage(
                requestedPage,
                pageable -> courseRepository
                        .findByIsPublishedTrueAndCategoryCodeOrderBySortOrderAsc(code, pageable)
        );
    }


    private Page<Course> publishedPage(
            int requestedPage,
            Function<Pageable, Page<Course>> fetch
    ) {
        Page<Course> firstPage = fetch.apply(PageRequest.of(0, CATALOG_PAGE_SIZE));

        int lastPage = Math.max(0, firstPage.getTotalPages() - 1);
        int safePage = Math.max(0, Math.min(requestedPage, lastPage));

        return safePage == 0
                ? firstPage
                : fetch.apply(PageRequest.of(safePage, CATALOG_PAGE_SIZE));
    }


    @Override
    @Transactional(readOnly = true)
    public List<DirectionView> getDirections() {

        Map<String, List<Course>> coursesByDirection = courseRepository
                .findByIsPublishedTrueOrderBySortOrderAsc()
                .stream()
                .filter(course -> Boolean.TRUE.equals(course.getIsPublished()))
                .collect(Collectors.groupingBy(
                        course -> course.getCategory().getCode()
                ));

        return categoryRepository.findAllByOrderBySortOrderAsc()
                .stream()
                .filter(category ->
                        COURSE_DIRECTIONS.contains(category.getCode()))
                .map(category -> new DirectionView(
                        category.getCode(),
                        coursesByDirection.getOrDefault(
                                category.getCode(),
                                List.of()
                        )
                ))
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    public List<Course> findPublishedCourses() {
        return courseRepository.findByIsPublishedTrueOrderBySortOrderAsc();
    }

}