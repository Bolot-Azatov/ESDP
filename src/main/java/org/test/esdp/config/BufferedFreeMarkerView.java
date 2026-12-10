package org.test.esdp.config;

import freemarker.core.Environment;
import freemarker.template.SimpleHash;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.view.freemarker.FreeMarkerView;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

/**
 * Представление FreeMarker для страниц сайта (SCRUM-612).
 * <p>
 * 1. Не копирует модель в атрибуты запроса. Стандартный FreeMarkerView делает это для JSP-тегов,
 * а шаблонам модель передаётся напрямую. Если шаблон падал, эти копии (currentUser,
 * BindingResult.currentUser, springMacroRequestContext) доезжали до /error и совпадали с моделью
 * страницы ошибки — вошедший пользователь видел голую страницу Tomcat вместо error/500.
 * <p>
 * 2. Сначала собирает страницу в памяти и отдаёт её целиком. При ошибке в середине шаблона
 * ответ ещё не отправлен, и Spring показывает error/500 вместо обрезанной страницы.
 */
public class BufferedFreeMarkerView extends FreeMarkerView {

    private static final int INITIAL_BUFFER_SIZE = 16 * 1024;

    @Override
    protected void exposeModelAsRequestAttributes(Map<String, Object> model, HttpServletRequest request) {
        // модель уходит в шаблон напрямую, в атрибутах запроса она не нужна
    }

    @Override
    protected void processTemplate(Template template, SimpleHash model, HttpServletResponse response)
            throws IOException, TemplateException {
        StringWriter page = new StringWriter(INITIAL_BUFFER_SIZE);
        Environment env = template.createProcessingEnvironment(model, page);
        env.setOutputEncoding(response.getCharacterEncoding());
        env.process();
        response.getWriter().write(page.toString());
    }
}
