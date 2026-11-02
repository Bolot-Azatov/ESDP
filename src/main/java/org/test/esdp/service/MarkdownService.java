package org.test.esdp.service;

public interface MarkdownService {

    String toHtml(String text);

    // Текст без разметки, одной строкой — для карточек и коротких описаний
    String toPlainText(String text);
}
