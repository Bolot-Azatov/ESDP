package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.Course;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.service.CourseService;

@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final CourseRepository courseRepository;
    private final CourseService courseService;

    @GetMapping("/courses")
    public String courses(Model model) {
        model.addAttribute("courses", courseRepository.findByIsPublishedTrueOrderBySortOrderAsc());
        return "courses";
    }

    @GetMapping("/courses/{id}")
    public String course(@PathVariable Long id, Model model) {
        CourseStructure structure = courseService.getStructure(id);
        Course course = structure.getCourse();

        if (!Boolean.TRUE.equals(course.getIsPublished())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Курс не найден");
        }

        model.addAttribute("course", course);
        model.addAttribute("structure", structure);
        return "course";
    }
}