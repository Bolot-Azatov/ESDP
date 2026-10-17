package org.test.esdp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LegalController {

    @GetMapping("/legal/offer")
    public String offer() {
        return "legal/offer";
    }

    @GetMapping("/legal/privacy")
    public String privacy() {
        return "legal/privacy";
    }

    @GetMapping("/legal/personal-data")
    public String personalData() {
        return "legal/personal-data";
    }
}