package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.service.PracticeService;

@Controller
@RequiredArgsConstructor
public class CuratorSubmissionController {

    private final PracticeService practiceService;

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
}