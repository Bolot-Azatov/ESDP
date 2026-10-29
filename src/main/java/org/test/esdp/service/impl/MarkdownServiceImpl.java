package org.test.esdp.service.impl;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Service;
import org.test.esdp.service.MarkdownService;

@Service
public class MarkdownServiceImpl implements MarkdownService {

    private final Parser parser = Parser.builder().build();

    // escapeHtml: сырой HTML (например <script>) выводится как текст
    // sanitizeUrls: ссылки вида javascript:... не работают
    // softbreak: одиночный перенос строки остаётся переносом, как в старых уроках
    private final HtmlRenderer renderer = HtmlRenderer.builder()
            .escapeHtml(true)
            .sanitizeUrls(true)
            .softbreak("<br>\n")
            .build();

    @Override
    public String toHtml(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return renderer.render(parser.parse(text));
    }
}
