package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.test.esdp.service.MarkdownService;

@Controller
@RequiredArgsConstructor
public class AdminMarkdownController {

    private final MarkdownService markdownService;

    // Предпросмотр для панели форматирования: принимает текст, отдаёт готовый HTML
    @PostMapping(value = "/admin/markdown/preview", produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    @ResponseBody
    public String preview(@RequestParam(required = false) String text) {
        return markdownService.toHtml(text);
    }
}
