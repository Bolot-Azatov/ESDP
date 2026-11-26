package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.DirectionView;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Category;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.CategoryRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.service.CourseService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final ModuleItemRepository moduleItemRepository;
    private final CategoryRepository categoryRepository;
    private static final int CATALOG_PAGE_SIZE = 12;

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

        Page<Course> firstPage =
                courseRepository.findByIsPublishedTrueOrderBySortOrderAsc(
                        PageRequest.of(0, CATALOG_PAGE_SIZE)
                );

        int lastPage = Math.max(
                0,
                firstPage.getTotalPages() - 1
        );

        int safePage = Math.max(
                0,
                Math.min(requestedPage, lastPage)
        );

        if (safePage == 0) {
            return firstPage;
        }

        return courseRepository.findByIsPublishedTrueOrderBySortOrderAsc(
                PageRequest.of(safePage, CATALOG_PAGE_SIZE)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> findPublishedCourses() {
        return courseRepository.findByIsPublishedTrueOrderBySortOrderAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectionView> getDirections() {

        List<Category> categories = categoryRepository.findAllByOrderBySortOrderAsc();
        List<Course> courses = courseRepository.findByIsPublishedTrueOrderBySortOrderAsc();

        List<DirectionView> directions = new ArrayList<>();

        for (Category category : categories) {

            List<Course> directionCourses = new ArrayList<>();

            for (Course course : courses) {
                if (course.getCategory() != null
                        && category.getId().equals(course.getCategory().getId())) {
                    directionCourses.add(course);
                }
            }

            directions.add(new DirectionView(
                    category.getCode(),
                    category.getTitle(),
                    directionCourses
            ));
        }

        return directions;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDirection(String code) {
        return code != null
                && !code.isBlank()
                && categoryRepository.existsByCode(code);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Course> findPublishedPage(String direction, int requestedPage) {

        if (!isDirection(direction)) {
            return findPublishedPage(requestedPage);
        }

        Page<Course> firstPage =
                courseRepository.findByIsPublishedTrueAndCategoryCodeOrderBySortOrderAsc(
                        direction,
                        PageRequest.of(0, CATALOG_PAGE_SIZE)
                );

        int lastPage = Math.max(0, firstPage.getTotalPages() - 1);
        int safePage = Math.max(0, Math.min(requestedPage, lastPage));

        if (safePage == 0) {
            return firstPage;
        }

        return courseRepository.findByIsPublishedTrueAndCategoryCodeOrderBySortOrderAsc(
                direction,
                PageRequest.of(safePage, CATALOG_PAGE_SIZE)
        );
    }

}