package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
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
}