package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkdownServiceImplTest {

    private final MarkdownServiceImpl markdownService = new MarkdownServiceImpl();

    @Test
    void scriptBlockIsShownAsText() {
        String html = markdownService.toHtml("<script>alert(1)</script>");

        assertFalse(html.contains("<script"));
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
    }

    @Test
    void inlineHtmlInsideTextIsShownAsText() {
        String html = markdownService.toHtml("Привет <img src=x onerror=alert(1)>");

        assertFalse(html.contains("<img"));
        assertTrue(html.contains("&lt;img src=x onerror=alert(1)&gt;"));
    }

    @Test
    void javascriptLinkIsNotClickable() {
        String html = markdownService.toHtml("[нажми](javascript:alert(1))");

        assertFalse(html.contains("javascript:"));
    }

    @Test
    void normalLinkIsKept() {
        String html = markdownService.toHtml("[сайт](https://example.com/about)");

        assertTrue(html.contains("href=\"https://example.com/about\""), html);
        assertTrue(html.contains(">сайт</a>"), html);
    }

    @Test
    void singleLineBreakBecomesBr() {
        String html = markdownService.toHtml("первая строка\nвторая строка");

        assertTrue(html.contains("первая строка<br>"));
        assertTrue(html.contains("вторая строка"));
    }

    @Test
    void basicFormattingIsRendered() {
        String html = markdownService.toHtml("## Заголовок\n\n**жирный** и *курсив*\n\n- пункт\n\n> цитата");

        assertTrue(html.contains("<h2>Заголовок</h2>"));
        assertTrue(html.contains("<strong>жирный</strong>"));
        assertTrue(html.contains("<em>курсив</em>"));
        assertTrue(html.contains("<li>пункт</li>"));
        assertTrue(html.contains("<blockquote>"));
    }

    @Test
    void emptyTextGivesEmptyString() {
        assertEquals("", markdownService.toHtml(null));
        assertEquals("", markdownService.toHtml("   "));
        assertEquals("", markdownService.toPlainText(null));
        assertEquals("", markdownService.toPlainText(""));
    }

    @Test
    void plainTextHasNoMarkup() {
        String text = markdownService.toPlainText("**жирный** и *курсив*");

        assertEquals("жирный и курсив", text);
    }
}
