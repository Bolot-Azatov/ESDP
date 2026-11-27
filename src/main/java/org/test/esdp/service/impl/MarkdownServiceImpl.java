package org.test.esdp.service.impl;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.commonmark.renderer.text.TextContentRenderer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;
import org.test.esdp.service.MarkdownService;

import java.util.regex.Pattern;

@Service
public class MarkdownServiceImpl implements MarkdownService {

    private static final Pattern RICH_HTML_PATTERN = Pattern.compile(
            "(?is)<(p|h[1-6]|ul|ol|li|blockquote|table|thead|tbody|tfoot|tr|th|td|pre|hr|strong|em|u|s|del|div|span)(\\s|>|/>)"
    );

    private static final Safelist RICH_SAFELIST = new Safelist()
            .addTags("p", "br", "h1", "h2", "h3", "h4", "h5", "h6",
                    "strong", "b", "em", "i", "u", "s", "del", "sub", "sup",
                    "ul", "ol", "li", "blockquote", "a", "code", "pre", "hr",
                    "table", "thead", "tbody", "tfoot", "tr", "th", "td", "div", "span")
            .addAttributes("a", "href", "title", "target", "rel")
            .addAttributes("td", "colspan", "rowspan")
            .addAttributes("th", "colspan", "rowspan")
            .addProtocols("a", "href", "http", "https", "mailto", "tel");

    private static final Document.OutputSettings OUTPUT_SETTINGS =
            new Document.OutputSettings().prettyPrint(false);

    private final Parser parser = Parser.builder().build();

    private final HtmlRenderer renderer = HtmlRenderer.builder()
            .escapeHtml(true)
            .sanitizeUrls(true)
            .softbreak("<br>\n")
            .build();

    private final TextContentRenderer textRenderer = TextContentRenderer.builder().build();

    @Override
    public String toHtml(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        if (looksLikeRichHtml(text)) {
            return Jsoup.clean(text, "", RICH_SAFELIST, OUTPUT_SETTINGS).trim();
        }
        return renderer.render(parser.parse(text));
    }

    @Override
    public String toPlainText(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        if (looksLikeRichHtml(text)) {
            return Jsoup.parse(text).text().replaceAll("\\s+", " ").trim();
        }
        return textRenderer.render(parser.parse(text)).replaceAll("\\s+", " ").trim();
    }

    private boolean looksLikeRichHtml(String text) {
        return RICH_HTML_PATTERN.matcher(text).find();
    }
}