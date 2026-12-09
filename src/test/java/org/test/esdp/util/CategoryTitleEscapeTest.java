package org.test.esdp.util;

import freemarker.cache.ClassTemplateLoader;
import freemarker.cache.MultiTemplateLoader;
import freemarker.cache.StringTemplateLoader;
import freemarker.cache.TemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CategoryTitleEscapeTest {

    public static class FakeRequestContext {
        public String getMessage(String code, String defaultMessage) {
            return defaultMessage;
        }
    }

    @Test
    void htmlInCategoryTitleIsShownAsText() throws Exception {
        StringTemplateLoader pages = new StringTemplateLoader();
        pages.putTemplate("page.ftlh",
                "<#import \"macros/i18n.ftlh\" as i>${i.textOr(\"home.directions.x.title\", title)}");

        Configuration configuration = new Configuration(Configuration.VERSION_2_3_34);
        configuration.setTemplateLoader(new MultiTemplateLoader(new TemplateLoader[]{
                pages, new ClassTemplateLoader(getClass(), "/templates/")}));
        configuration.setRecognizeStandardFileExtensions(true);

        Map<String, Object> model = new HashMap<>();
        model.put("title", "<img src=x onerror=alert(1)>");
        model.put("springMacroRequestContext", new FakeRequestContext());

        Template template = configuration.getTemplate("page.ftlh");
        StringWriter out = new StringWriter();
        template.process(model, out);

        assertEquals("&lt;img src=x onerror=alert(1)&gt;", out.toString());
    }
}
