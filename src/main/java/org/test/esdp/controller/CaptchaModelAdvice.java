package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.test.esdp.service.CaptchaService;

@ControllerAdvice
@RequiredArgsConstructor
public class CaptchaModelAdvice {

    private final CaptchaService captchaService;

    @ModelAttribute("captchaSiteKey")
    public String captchaSiteKey() {
        return captchaService.getSiteKey();
    }
}
