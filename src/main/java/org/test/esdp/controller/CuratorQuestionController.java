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
public class CuratorQuestionController {

    private static final int PAGE_SIZE = 20;

    private final SupportService supportService;
    private final UserService userService;

    @GetMapping("/curator/questions")
    public String questions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String status,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        String tab = "all";
        SupportThread.ThreadStatus threadStatus = null;
        if ("waiting".equals(status)) {
            tab = "waiting";
            threadStatus = SupportThread.ThreadStatus.WAITING_CURATOR;
        } else if ("closed".equals(status)) {
            tab = "closed";
            threadStatus = SupportThread.ThreadStatus.CLOSED;
        }

        Page<SupportThread> threadsPage = supportService.getCuratorThreads(user, threadStatus, page, PAGE_SIZE);
        model.addAttribute("threads", threadsPage.getContent());
        model.addAttribute("page", threadsPage);
        model.addAttribute("tab", tab);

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
