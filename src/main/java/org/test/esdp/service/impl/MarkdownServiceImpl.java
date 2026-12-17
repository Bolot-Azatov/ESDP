package org.test.esdp.service.impl;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.commonmark.renderer.text.TextContentRenderer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ObjectStorage;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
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
                    "table", "thead", "tbody", "tfoot", "tr", "th", "td", "div", "span", "img")
            .addAttributes("a", "href", "title", "target", "rel")
            .addAttributes("img", "src", "alt", "width", "height")
            .addAttributes("td", "colspan", "rowspan")
            .addAttributes("th", "colspan", "rowspan")
            .addProtocols("a", "href", "http", "https", "mailto", "tel");

    private static final Document.OutputSettings OUTPUT_SETTINGS =
            new Document.OutputSettings().prettyPrint(false);

    private static final String IMAGE_SIZES = "(max-width: 768px) 100vw, 900px";

    @Autowired(required = false)
    private ObjectStorage objectStorage;

    private final Set<String> knownVariants = Collections.synchronizedSet(new HashSet<>());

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
            return keepOwnImages(Jsoup.clean(text, "", RICH_SAFELIST, OUTPUT_SETTINGS)).trim();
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

    private String keepOwnImages(String html) {
        if (!html.contains("<img")) {
            return html;
        }
        Document document = Jsoup.parseBodyFragment(html);
        document.outputSettings(OUTPUT_SETTINGS);
        for (Element img : document.select("img")) {
            String src = img.attr("src");
            if (!src.matches("/uploads/content/[0-9a-fA-F-]{36}\\.(?i:jpg|jpeg|png|webp)")) {
                img.remove();
            } else {
                img.attr("loading", "lazy");
                String srcset = buildSrcset(src);
                if (!srcset.isEmpty()) {
                    img.attr("srcset", srcset);
                    img.attr("sizes", IMAGE_SIZES);
                }
            }
        }
        return document.body().html();
    }

    private String buildSrcset(String src) {
        if (objectStorage == null) {
            return "";
        }

        String name = src.substring("/uploads/content/".length());
        int dot = name.lastIndexOf('.');
        String baseName = name.substring(0, dot);
        String extension = name.substring(dot);

        StringBuilder srcset = new StringBuilder();
        int[] widths = {480, 960};
        for (int width : widths) {
            String variant = baseName + "-" + width + "w" + extension;
            if (variantExists("content/" + variant)) {
                srcset.append("/uploads/content/").append(variant).append(" ").append(width).append("w, ");
            }
        }

        if (srcset.length() == 0) {
            return "";
        }

        srcset.append(src).append(" 1600w");
        return srcset.toString();
    }

    private boolean variantExists(String key) {
        if (knownVariants.contains(key)) {
            return true;
        }
        try {
            if (objectStorage.exists(key)) {
                knownVariants.add(key);
                return true;
            }
        } catch (IOException ex) {
            return false;
        }
        return false;
    }

    private boolean looksLikeRichHtml(String text) {
        return RICH_HTML_PATTERN.matcher(text).find();
    }
}