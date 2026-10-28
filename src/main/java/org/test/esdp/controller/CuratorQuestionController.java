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
import org.test.esdp.model.User;
import org.test.esdp.service.SupportService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
public class CuratorQuestionController {

    private final SupportService supportService;
    private final UserService userService;

    @GetMapping("/curator/questions")
    public String questions(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());

        model.addAttribute("threads", supportService.getCuratorThreads(user));

        return "curator/questions";
    }

    @GetMapping("/curator/questions/{id}")
    public String question(
            @PathVariable Long id,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        model.addAttribute("thread", supportService.getForUser(id, user));

        return "curator/question";
    }

    @PostMapping("/curator/questions/{id}")
    public String reply(
            @PathVariable Long id,
            @RequestParam(required = false) String text,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        User user = userService.getByEmail(authentication.getName());

        try {
            supportService.reply(id, user, text);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("replyError", e.getMessage());
        }

        return "redirect:/curator/questions/" + id;
    }

    @PostMapping("/curator/questions/{id}/close")
    public String close(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = userService.getByEmail(authentication.getName());

        supportService.close(id, user);

        return "redirect:/curator/questions/" + id;
    }
}
