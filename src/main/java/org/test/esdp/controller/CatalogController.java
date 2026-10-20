package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.repository.CourseRepository;

@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final CourseRepository courseRepository;

    @GetMapping("/courses")
    public String courses(Model model) {
        model.addAttribute("courses", courseRepository.findByIsPublishedTrueOrderBySortOrderAsc());
        return "courses";
    }
}