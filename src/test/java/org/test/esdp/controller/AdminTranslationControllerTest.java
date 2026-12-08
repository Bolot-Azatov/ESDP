package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.CourseTranslationForm;
import org.test.esdp.dto.ItemTranslationForm;
import org.test.esdp.dto.ModuleTranslationForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.TranslationStatus;
import org.test.esdp.service.AdminModuleService;
import org.test.esdp.service.AdminTranslationService;
import org.test.esdp.service.MarkdownService;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminTranslationController.class)
class AdminTranslationControllerTest extends ControllerTestBase {

    @MockitoBean
    private AdminTranslationService adminTranslationService;
    @MockitoBean
    private AdminModuleService adminModuleService;
    @MockitoBean
    private MarkdownService markdownService;

    private final String longTitle = "a".repeat(256);
    private Map<String, TranslationStatus> itemStatus;

    @BeforeEach
    void setUp() {
        Course course = Course.builder().title("Курс").build();
        course.setId(5L);
        Module module = new Module();
        module.setId(3L);
        module.setTitle("Модуль 1");
        module.setCourse(course);
        ModuleItem item = new ModuleItem();
        item.setId(20L);
        item.setTitle("Урок");
        item.setModule(module);

        Map<String, TranslationStatus> moduleStatus = Map.of("ky", TranslationStatus.PARTIAL);
        itemStatus = Map.of("en", TranslationStatus.READY);

        when(adminModuleService.getCourse(5L)).thenReturn(course);
        when(adminModuleService.getModule(3L)).thenReturn(module);
        when(adminModuleService.getItem(20L)).thenReturn(item);
        when(adminTranslationService.getCourseStatuses(5L)).thenReturn(Map.of("ky", TranslationStatus.NONE));
        when(adminTranslationService.getModuleStatuses(5L)).thenReturn(Map.of("3", moduleStatus));
        when(adminTranslationService.getItemStatuses(3L)).thenReturn(Map.of("20", itemStatus));
        when(adminTranslationService.getCourseForm(5L, ContentLanguage.KY)).thenReturn(new CourseTranslationForm());
        when(adminTranslationService.getModuleForm(3L, ContentLanguage.KY)).thenReturn(new ModuleTranslationForm());
        when(adminTranslationService.getItemForm(20L, ContentLanguage.EN)).thenReturn(new ItemTranslationForm());
    }

    @Test
    void guestRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/courses/5/translations/ky"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void curatorGets403() throws Exception {
        mockMvc.perform(get("/admin/courses/5/translations/ky"))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ru", "de"})
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void baseOrUnknownLanguageGives404(String lang) throws Exception {
        mockMvc.perform(get("/admin/courses/5/translations/" + lang))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void courseFormOpens() throws Exception {
        mockMvc.perform(get("/admin/courses/5/translations/ky"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/translation-form"))
                .andExpect(model().attribute("kind", "course"))
                .andExpect(model().attribute("language", ContentLanguage.KY))
                .andExpect(model().attribute("action", "/admin/courses/5/translations/ky"))
                .andExpect(model().attribute("backUrl", "/admin/courses/5/modules"))
                .andExpect(model().attribute("editUrl", "/admin/courses/5/edit"))
                .andExpect(model().attribute("statuses", Map.of("ky", TranslationStatus.NONE)))
                .andExpect(model().attribute("languages", List.of(ContentLanguage.KY, ContentLanguage.EN)))
                .andExpect(model().attributeExists("translationForm"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void saveCourseRedirectsWithMessage() throws Exception {
        when(adminTranslationService.saveCourse(eq(5L), eq(ContentLanguage.KY), any(CourseTranslationForm.class)))
                .thenReturn(TranslationStatus.READY);

        mockMvc.perform(post("/admin/courses/5/translations/ky").param("title", "Курс KY").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/courses/5/translations/ky"))
                .andExpect(flash().attribute("versionMessage",
                        "Перевод курса (Кыргызча) сохранён: заполнен полностью, ученики видят курс на языке «Кыргызча»"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void saveCourseWithoutCsrfGets403() throws Exception {
        mockMvc.perform(post("/admin/courses/5/translations/ky").param("title", "Курс KY"))
                .andExpect(status().isForbidden());

        verify(adminTranslationService, never()).saveCourse(any(), any(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidCourseReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/courses/5/translations/ky").param("title", "<b>").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/translation-form"))
                .andExpect(model().attributeHasFieldErrors("translationForm", "title"))
                .andExpect(model().attribute("kind", "course"));

        verify(adminTranslationService, never()).saveCourse(any(), any(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void deleteCourseRedirectsWithMessage() throws Exception {
        mockMvc.perform(post("/admin/courses/5/translations/en/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/courses/5/translations/en"))
                .andExpect(flash().attribute("versionMessage", "Перевод курса (English) удалён"));

        verify(adminTranslationService).deleteCourse(5L, ContentLanguage.EN);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void moduleFormOpens() throws Exception {
        mockMvc.perform(get("/admin/modules/3/translations/ky"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/translation-form"))
                .andExpect(model().attribute("kind", "module"))
                .andExpect(model().attributeExists("course", "module", "translationForm"))
                .andExpect(model().attribute("backUrl", "/admin/courses/5/modules"))
                .andExpect(model().attribute("editUrl", "/admin/modules/3/edit"))
                .andExpect(model().attribute("statuses", Map.of("ky", TranslationStatus.PARTIAL)));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void saveModuleRedirectsWithMessage() throws Exception {
        when(adminTranslationService.saveModule(eq(3L), eq(ContentLanguage.KY), any(ModuleTranslationForm.class)))
                .thenReturn(TranslationStatus.NONE);

        mockMvc.perform(post("/admin/modules/3/translations/ky").param("title", "").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/modules/3/translations/ky"))
                .andExpect(flash().attribute("versionMessage",
                        "Перевод модуля «Модуль 1» (Кыргызча) сохранён: перевода нет, ученики видят модуль на русском"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidModuleReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/modules/3/translations/ky").param("title", longTitle).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/translation-form"))
                .andExpect(model().attributeHasFieldErrors("translationForm", "title"))
                .andExpect(model().attribute("kind", "module"));

        verify(adminTranslationService, never()).saveModule(any(), any(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void deleteModuleRedirectsWithMessage() throws Exception {
        mockMvc.perform(post("/admin/modules/3/translations/ky/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/modules/3/translations/ky"))
                .andExpect(flash().attribute("versionMessage", "Перевод модуля «Модуль 1» (Кыргызча) удалён"));

        verify(adminTranslationService).deleteModule(3L, ContentLanguage.KY);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void itemFormOpens() throws Exception {
        mockMvc.perform(get("/admin/items/20/translations/en"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/translation-form"))
                .andExpect(model().attribute("kind", "item"))
                .andExpect(model().attributeExists("course", "module", "item", "translationForm"))
                .andExpect(model().attribute("backUrl", "/admin/modules/3/items"))
                .andExpect(model().attribute("editUrl", "/admin/items/20/edit"))
                .andExpect(model().attribute("statuses", itemStatus));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void saveItemRedirectsWithMessage() throws Exception {
        when(adminTranslationService.saveItem(eq(20L), eq(ContentLanguage.EN), any(ItemTranslationForm.class)))
                .thenReturn(TranslationStatus.PARTIAL);

        mockMvc.perform(post("/admin/items/20/translations/en").param("title", "Lesson").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/items/20/translations/en"))
                .andExpect(flash().attribute("versionMessage",
                        "Перевод элемента «Урок» (English) сохранён: заполнен не полностью, пока ученики видят элемент на русском"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void javascriptVideoUrlIsRejected() throws Exception {
        mockMvc.perform(post("/admin/items/20/translations/en").param("videoUrl", "javascript:alert(1)").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/translation-form"))
                .andExpect(model().attributeHasFieldErrorCode("translationForm", "videoUrl", "VideoUrl"));

        verify(adminTranslationService, never()).saveItem(any(), any(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidItemReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/items/20/translations/en").param("videoUrl", longTitle).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/translation-form"))
                .andExpect(model().attributeHasFieldErrors("translationForm", "videoUrl"))
                .andExpect(model().attribute("kind", "item"));

        verify(adminTranslationService, never()).saveItem(any(), any(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void deleteItemRedirectsWithMessage() throws Exception {
        mockMvc.perform(post("/admin/items/20/translations/en/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/items/20/translations/en"))
                .andExpect(flash().attribute("versionMessage", "Перевод элемента «Урок» (English) удалён"));

        verify(adminTranslationService).deleteItem(20L, ContentLanguage.EN);
    }
}
