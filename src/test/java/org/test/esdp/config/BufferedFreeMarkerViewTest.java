package org.test.esdp.config;

import freemarker.template.Configuration;
import freemarker.template.SimpleHash;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BufferedFreeMarkerViewTest {

    private final BufferedFreeMarkerView view = new BufferedFreeMarkerView();
    private final Configuration configuration = new Configuration(Configuration.VERSION_2_3_33);

    BufferedFreeMarkerViewTest() {
        configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
    }

    @Test
    void brokenTemplateWritesNothingSoErrorPageCanBeShown() throws Exception {
        Template template = new Template("broken", "<p>Начало страницы</p>${missing.value}", configuration);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThrows(TemplateException.class,
                () -> view.processTemplate(template, new SimpleHash(configuration.getObjectWrapper()), response));

        assertEquals("", response.getContentAsString());
        assertFalse(response.isCommitted());
    }

    @Test
    void pageIsWrittenWhole() throws Exception {
        Template template = new Template("page", "<p>${name}</p>", configuration);
        SimpleHash model = new SimpleHash(configuration.getObjectWrapper());
        model.put("name", "Анна");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setCharacterEncoding("UTF-8");

        view.processTemplate(template, model, response);

        assertEquals("<p>Анна</p>", response.getContentAsString());
    }

    @Test
    void modelIsNotCopiedToRequestAttributes() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        view.exposeModelAsRequestAttributes(Map.of("currentUser", "user"), request);

        assertNull(request.getAttribute("currentUser"));
    }
}
