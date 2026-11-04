package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.dto.StudentPracticeRowView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;

import java.util.List;

// «Мои практики» в кабинете ученика (128)
@Controller
@RequiredArgsConstructor
public class CabinetPracticeController {

    private static final int PAGE_SIZE = 20;

    private static final List<PracticeSubmission.ReviewStatus> STATUSES = List.of(
            PracticeSubmission.ReviewStatus.SUBMITTED,
            PracticeSubmission.ReviewStatus.REVISION_NEEDED,
            PracticeSubmission.ReviewStatus.APPROVED
    );

    private final PracticeService practiceService;
    private final AccessService accessService;
    private final UserService userService;

    @GetMapping("/cabinet/practices")
    public String practices(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long courseId,
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());
        PracticeSubmission.ReviewStatus selectedStatus = parseStatus(status);

        Page<StudentPracticeRowView> practicesPage =
                practiceService.getStudentPractices(user, courseId, selectedStatus, page, PAGE_SIZE);

        List<Course> courses = accessService.getActiveEnrollments(user).stream()
                .map(Enrollment::getCourse)
                .toList();

        model.addAttribute("practices", practicesPage.getContent());
        model.addAttribute("page", practicesPage);
        model.addAttribute("statuses", STATUSES);
        model.addAttribute("selectedStatus", selectedStatus != null ? selectedStatus.name() : "");
        model.addAttribute("courses", courses);
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("stats", practiceService.getStudentStats(user, courseId));

        return "cabinet/practices";
    }

    // Фрагмент с полной рецензией: подгружается на странице по клику на строку (128.4)
    @GetMapping("/cabinet/practices/{id}")
    public String practiceDetail(
            @PathVariable Long id,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        model.addAttribute("practice", practiceService.getStudentPracticeDetail(id, user));
        practiceService.markFeedbackAsViewed(id, user);

        return "cabinet/_practice-detail";
    }

    // Неизвестный статус в адресе — показываем все работы, а не ошибку
    private PracticeSubmission.ReviewStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return PracticeSubmission.ReviewStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
