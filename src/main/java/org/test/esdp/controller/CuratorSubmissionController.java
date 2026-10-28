package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.PracticeSubmissionDetailView;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
public class CuratorSubmissionController {

    private final PracticeService practiceService;
    private final UserService userService;

    @GetMapping("/curator/submissions")
    public String submissions(
            @RequestParam(required = false) PracticeSubmission.ReviewStatus status,
            Authentication authentication,
            Model model
    ) {
        model.addAttribute("submissions", practiceService.getSubmissionsForCurator(authentication.getName(), status));
        model.addAttribute("statuses", PracticeSubmission.ReviewStatus.values());
        model.addAttribute("selectedStatus", status != null ? status : PracticeSubmission.ReviewStatus.SUBMITTED);
        return "curator/submissions";
    }

    @GetMapping("/curator/submissions/{id}")
    public String viewSubmission(
            @PathVariable Long id,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());
        PracticeSubmissionDetailView submission = practiceService.getSubmissionForCurator(id, user);

        model.addAttribute("sub", submission);
        return "curator/submission";
    }

    @PostMapping("/curator/submissions/{id}/review")
    public String reviewSubmission(
            @PathVariable Long id,
            @RequestParam String decision,
            @RequestParam(required = false) String feedback,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        User user = userService.getByEmail(authentication.getName());

        try {
            practiceService.review(id, user, decision, feedback);
            redirectAttributes.addFlashAttribute("reviewSuccess", "Решение по заданию успешно сохранено");
            return "redirect:/curator/submissions";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("reviewError", e.getMessage());
            return "redirect:/curator/submissions/" + id;
        }
    }
}