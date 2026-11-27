package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseText;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final CourseService courseService;
    private final AccessService accessService;
    private final UserService userService;
    private final MarkdownService markdownService;
    private final ContentTranslationService contentTranslationService;

    private static final List<String> SORTS = List.of("order", "price-asc", "price-desc", "modules");

    @GetMapping("/courses")
    public String courses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String sort,
            Locale locale,
            Model model
    ) {

        String currentDirection = null;
        if (courseService.isDirection(direction)) {
            currentDirection = direction;
        }

        String query = q == null ? "" : q.trim();
        if (query.length() > 100) {
            query = query.substring(0, 100);
        }

        String currentSort = sort != null && SORTS.contains(sort) ? sort : "order";
        ContentLanguage language = ContentLanguage.from(locale);

        Page<Course> coursePage = courseService.searchPublished(
                currentDirection,
                query,
                currentSort,
                language,
                page
        );

        Map<Long, CourseText> texts = contentTranslationService.getCourseTexts(
                coursePage.getContent(),
                language
        );

        Map<String, String> cardTitles = new HashMap<>();
        Map<String, String> cardTexts = new HashMap<>();

        for (Course course : coursePage.getContent()) {

            CourseText text = texts.get(course.getId());
            if (text == null) {
                continue;
            }

            cardTitles.put(String.valueOf(course.getId()), text.getTitle());

            cardTexts.put(
                    String.valueOf(course.getId()),
                    markdownService.toPlainText(
                            text.getDescription()
                    )
            );
        }

        model.addAttribute("page", coursePage);
        model.addAttribute("cardTitles", cardTitles);
        model.addAttribute("cardTexts", cardTexts);
        model.addAttribute("directions", courseService.getDirections());
        model.addAttribute("direction", currentDirection);
        model.addAttribute("query", query);
        model.addAttribute("sort", currentSort);
        model.addAttribute("sorts", SORTS);
        model.addAttribute("accessDays", courseService.getCommonAccessDays());

        return "courses";
    }

    @GetMapping("/courses/{id}")
    public String course(
            @PathVariable Long id,
            Authentication authentication,
            Locale locale,
            Model model
    ) {

        CourseStructure structure = courseService.getStructure(id);
        Course course = structure.getCourse();

        if (!Boolean.TRUE.equals(course.getIsPublished())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Курс не найден"
            );
        }

        boolean hasAccess = false;

        if (authentication != null
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            User user = userService.getByEmail(
                    authentication.getName()
            );

            hasAccess = accessService.hasAccess(user, id);
        }

        ContentLanguage language = ContentLanguage.from(locale);
        CourseText text = contentTranslationService.getCourseText(course, language);

        model.addAttribute("course", course);
        model.addAttribute("text", text);
        model.addAttribute("tx", contentTranslationService.getTexts(structure, language));

        model.addAttribute(
                "descriptionHtml",
                markdownService.toHtml(text.getDescription())
        );
        model.addAttribute(
                "curatorInfoHtml",
                markdownService.toHtml(text.getCuratorInfo())
        );
        model.addAttribute(
                "certificateRulesHtml",
                markdownService.toHtml(text.getCertificateRules())
        );

        model.addAttribute("structure", structure);
        model.addAttribute("hasAccess", hasAccess);

        return "course";
    }
}