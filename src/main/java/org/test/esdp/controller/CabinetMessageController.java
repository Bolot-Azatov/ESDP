package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;
import org.test.esdp.service.SupportService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
public class CabinetMessageController {

    private static final int PAGE_SIZE = 20;

    private final SupportService supportService;
    private final UserService userService;

    @GetMapping("/cabinet/messages")
    public String messages(
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        Page<SupportThread> threadsPage = supportService.getStudentThreads(user, page, PAGE_SIZE);
        model.addAttribute("threads", threadsPage.getContent());
        model.addAttribute("page", threadsPage);

        return "messages";
    }

    @GetMapping("/cabinet/messages/{id}")
    public String thread(
            @PathVariable Long id,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        model.addAttribute("thread", supportService.getForUser(id, user));
        model.addAttribute("me", user);

        return "message-thread";
    }

    @PostMapping("/cabinet/messages/{id}")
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

        return "redirect:/cabinet/messages/" + id;
    }
}
