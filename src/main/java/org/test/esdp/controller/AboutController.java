package org.test.esdp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AboutController {

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/expert")
    public String expert() {
        return "expert";
    }

    @GetMapping("/corporate")
    public String corporate() {
        return "corporate";
    }
}