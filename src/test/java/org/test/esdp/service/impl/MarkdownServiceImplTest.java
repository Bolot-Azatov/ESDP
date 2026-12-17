package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;
import org.test.esdp.service.ObjectStorage;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    @Test
    void richHtmlFromEditorIsKeptAndSanitized() {
        String html = markdownService.toHtml(
                "<p><strong>Важно</strong>: текст</p><script>alert(1)</script><p onclick=\"alert(1)\"><a href=\"javascript:alert(1)\">ссылка</a></p>");

        assertTrue(html.contains("<strong>Важно</strong>"));
        assertFalse(html.contains("<script"));
        assertFalse(html.contains("onclick"));
        assertFalse(html.contains("javascript:"));
    }

    @Test
    void richHtmlToPlainTextRemovesTags() {
        String plain = markdownService.toPlainText("<h2>Заголовок</h2><p>Первый <strong>абзац</strong></p>");

        assertEquals("Заголовок Первый абзац", plain);
    }

    @Test
    void uploadedContentImageIsKept() {
        String html = markdownService.toHtml("<p>Схема</p><p><img src=\"/uploads/content/0f8fad5b-d9cb-469f-a165-70867728950e.png\" alt=\"схема\" onerror=\"alert(1)\"></p>");

        assertTrue(html.contains("src=\"/uploads/content/0f8fad5b-d9cb-469f-a165-70867728950e.png\""), html);
        assertTrue(html.contains("alt=\"схема\""), html);
        assertFalse(html.contains("onerror"), html);
    }

    @Test
    void foreignImageIsRemoved() {
        String html = markdownService.toHtml("<p>Текст</p><p><img src=\"https://evil.example/x.png\"><img src=\"javascript:alert(1)\"></p>");

        assertFalse(html.contains("<img"), html);
        assertTrue(html.contains("Текст"), html);
    }

    @Test
    void ownImageGetsSrcsetWhenVariantsExist(@TempDir Path tempDir) throws Exception {
        MarkdownServiceImpl service = new MarkdownServiceImpl();
        ReflectionTestUtils.setField(service, "objectStorage", new LocalObjectStorage(tempDir));
        Path folder = Files.createDirectories(tempDir.resolve("content"));
        String name = "123e4567-e89b-12d3-a456-426614174000";
        Files.write(folder.resolve(name + "-480w.png"), new byte[]{1});
        Files.write(folder.resolve(name + "-960w.png"), new byte[]{1});

        String html = service.toHtml("<p><img src=\"/uploads/content/" + name + ".png\"></p>");

        assertTrue(html.contains("srcset=\"/uploads/content/" + name + "-480w.png 480w, /uploads/content/"
                + name + "-960w.png 960w, /uploads/content/" + name + ".png 1600w\""), html);
        assertTrue(html.contains("sizes=\"(max-width: 768px) 100vw, 900px\""), html);
    }

    @Test
    void ownImageWithoutVariantsHasNoSrcset(@TempDir Path tempDir) {
        MarkdownServiceImpl service = new MarkdownServiceImpl();
        ReflectionTestUtils.setField(service, "objectStorage", new LocalObjectStorage(tempDir));

        String html = service.toHtml("<p><img src=\"/uploads/content/123e4567-e89b-12d3-a456-426614174000.png\"></p>");

        assertTrue(html.contains("<img"), html);
        assertFalse(html.contains("srcset"), html);
    }

    @Test
    void variantsAreFoundInRemoteStorageAndRemembered() throws Exception {
        ObjectStorage storage = mock(ObjectStorage.class);
        String name = "123e4567-e89b-12d3-a456-426614174000";
        when(storage.exists("content/" + name + "-480w.jpg")).thenReturn(true);
        when(storage.exists("content/" + name + "-960w.jpg")).thenReturn(true);
        MarkdownServiceImpl service = new MarkdownServiceImpl();
        ReflectionTestUtils.setField(service, "objectStorage", storage);
        String text = "<p><img src=\"/uploads/content/" + name + ".jpg\"></p>";

        String first = service.toHtml(text);
        String second = service.toHtml(text);

        assertTrue(first.contains("/uploads/content/" + name + "-480w.jpg 480w"), first);
        assertEquals(first, second);
        verify(storage, times(1)).exists("content/" + name + "-480w.jpg");
        verify(storage, times(1)).exists("content/" + name + "-960w.jpg");
    }
}
