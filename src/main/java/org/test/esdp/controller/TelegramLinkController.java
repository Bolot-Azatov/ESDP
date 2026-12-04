package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.User;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.TelegramLinkService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
public class TelegramLinkController {

    private final UserService userService;
    private final TelegramBotService bot;
    private final TelegramLinkService linkService;

    @GetMapping("/curator/telegram")
    public String curatorSettings(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        model.addAttribute("telegramEnabled", bot.isEnabled());
        model.addAttribute("telegramLinked", user.getTelegramChatId() != null);
        return "curator/telegram";
    }

    @PostMapping("/telegram/link")
    public String link(Authentication authentication, RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        return linkService.createLink(user)
                .map(url -> "redirect:" + url)
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("telegramUnavailable", true);
                    return "redirect:" + settingsPage(user);
                });
    }

    @PostMapping("/telegram/unlink")
    public String unlink(Authentication authentication, RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        linkService.unlink(user);
        redirectAttributes.addFlashAttribute("telegramUnlinked", true);
        return "redirect:" + settingsPage(user);
    }

    private String settingsPage(User user) {
        return user.getRole() == User.Role.STUDENT ? "/cabinet/profile" : "/curator/telegram";
    }
}
