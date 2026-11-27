package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.ModuleForm;
import org.test.esdp.dto.ModuleItemForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.service.AdminModuleService;
import org.test.esdp.service.AdminTranslationService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminModuleController.class)
class AdminModuleControllerTest extends ControllerTestBase {

    @MockitoBean
    private AdminModuleService adminModuleService;
    @MockitoBean
    private AdminTranslationService adminTranslationService;
    @MockitoBean
    private FileStorageService fileStorageService;
    @MockitoBean
    private MarkdownService markdownService;

    private Course course;
    private Module module;
    private Module otherModule;
    private ModuleItem item;
    private final MockMultipartFile pdf = new MockMultipartFile("pdfFile", "notes.pdf", "application/pdf", new byte[]{1});

    @BeforeEach
    void setUp() {
        course = Course.builder().title("Курс").build();
        course.setId(5L);
        module = new Module();
        module.setId(3L);
        module.setTitle("Модуль 1");
        module.setCourse(course);
        module.setIsActive(true);
        otherModule = new Module();
        otherModule.setId(4L);
        otherModule.setTitle("Модуль 2");
        otherModule.setCourse(course);

        item = new ModuleItem();
        item.setId(20L);
        item.setTitle("Урок");
        item.setModule(module);
        item.setIsActive(true);

        when(adminModuleService.getCourse(5L)).thenReturn(course);
        when(adminModuleService.getModules(5L)).thenReturn(List.of(module, otherModule));
        when(adminModuleService.getModule(3L)).thenReturn(module);
        when(adminModuleService.getItem(20L)).thenReturn(item);
        when(adminTranslationService.getCourseStatuses(5L)).thenReturn(Map.of());
        when(adminTranslationService.getModuleStatuses(5L)).thenReturn(Map.of());
        when(adminTranslationService.getItemStatuses(3L)).thenReturn(Map.of());
    }

    private MockMultipartHttpServletRequestBuilder validItem(String url, String type) {
        return multipart(url)
                .param("title", "Новый урок")
                .param("itemType", type)
                .param("orderIndex", "2")
                .with(csrf());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void curatorGets403() throws Exception {
        mockMvc.perform(get("/admin/courses/5/modules"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void modulesPageSuggestsNextNumber() throws Exception {
        when(adminModuleService.nextModuleNumber(5L)).thenReturn(3);

        ModuleForm form = (ModuleForm) mockMvc.perform(get("/admin/courses/5/modules"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/modules"))
                .andExpect(model().attribute("course", course))
                .andExpect(model().attribute("modules", List.of(module, otherModule)))
                .andExpect(model().attribute("languages", ContentLanguage.translations()))
                .andExpect(model().attributeExists("courseTranslationStatuses", "translationStatuses"))
                .andReturn().getModelAndView().getModel().get("moduleForm");

        assertEquals(3, form.getOrderIndex());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void moduleIsCreated() throws Exception {
        when(adminModuleService.createModule(eq(5L), any())).thenReturn(module);

        mockMvc.perform(post("/admin/courses/5/modules").with(csrf()).param("title", "Модуль 1").param("orderIndex", "1"))
                .andExpect(redirectedUrl("/admin/courses/5/modules"))
                .andExpect(flash().attributeExists("moduleMessage"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidModuleReturnsList() throws Exception {
        mockMvc.perform(post("/admin/courses/5/modules").with(csrf()).param("title", "").param("orderIndex", "0"))
                .andExpect(view().name("admin/modules"))
                .andExpect(model().attributeHasFieldErrors("moduleForm", "title", "orderIndex"));

        verify(adminModuleService, never()).createModule(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void moduleEditFormIsShown() throws Exception {
        ModuleForm form = new ModuleForm();
        when(adminModuleService.toModuleForm(3L)).thenReturn(form);

        mockMvc.perform(get("/admin/modules/3/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/module-form"))
                .andExpect(model().attribute("module", module))
                .andExpect(model().attribute("moduleForm", form));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void moduleIsUpdated() throws Exception {
        when(adminModuleService.updateModule(eq(3L), any())).thenReturn(module);

        mockMvc.perform(post("/admin/modules/3").with(csrf()).param("title", "Модуль 1").param("orderIndex", "1"))
                .andExpect(redirectedUrl("/admin/modules/3/edit"))
                .andExpect(flash().attributeExists("versionMessage"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidModuleUpdateReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/modules/3").with(csrf()).param("title", ""))
                .andExpect(view().name("admin/module-form"));

        verify(adminModuleService, never()).updateModule(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void moduleIsDisabledAndEnabled() throws Exception {
        when(adminModuleService.toggleModule(3L)).thenReturn(module);

        mockMvc.perform(post("/admin/modules/3/toggle").with(csrf()))
                .andExpect(redirectedUrl("/admin/courses/5/modules"))
                .andExpect(flash().attributeExists("moduleMessage"));

        module.setIsActive(false);
        mockMvc.perform(post("/admin/modules/3/toggle").with(csrf()))
                .andExpect(flash().attributeExists("moduleMessage"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void itemsPageIsShown() throws Exception {
        when(adminModuleService.getItems(3L)).thenReturn(List.of(item));

        mockMvc.perform(get("/admin/modules/3/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/items"))
                .andExpect(model().attribute("module", module))
                .andExpect(model().attribute("items", List.of(item)));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void itemIsDisabledAndEnabled() throws Exception {
        when(adminModuleService.toggleItem(20L)).thenReturn(item);

        mockMvc.perform(post("/admin/items/20/toggle").with(csrf()))
                .andExpect(redirectedUrl("/admin/modules/3/items"))
                .andExpect(flash().attributeExists("itemMessage"));

        item.setIsActive(false);
        mockMvc.perform(post("/admin/items/20/toggle").with(csrf()))
                .andExpect(flash().attributeExists("itemMessage"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void newItemFormHasDefaults() throws Exception {
        when(adminModuleService.nextItemNumber(3L)).thenReturn(4);

        ModuleItemForm form = (ModuleItemForm) mockMvc.perform(get("/admin/modules/3/items/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/item-form"))
                .andExpect(model().attribute("module", module))
                .andExpect(model().attribute("itemTypes", ModuleItem.ItemType.values()))
                .andExpect(model().attributeDoesNotExist("item"))
                .andReturn().getModelAndView().getModel().get("itemForm");

        assertEquals(4, form.getOrderIndex());
        assertTrue(form.getIsMandatory());
        assertEquals(7, form.getRitualFrequencyPerWeek());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void itemIsCreated() throws Exception {
        when(adminModuleService.createItem(eq(3L), any())).thenReturn(item);

        mockMvc.perform(validItem("/admin/modules/3/items", "THEORY"))
                .andExpect(redirectedUrl("/admin/modules/3/items"))
                .andExpect(flash().attributeExists("itemMessage"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void pdfMaterialIsUploaded() throws Exception {
        when(fileStorageService.save(any(), eq("materials"))).thenReturn("materials/notes.pdf");
        when(adminModuleService.createItem(eq(3L), any())).thenReturn(item);

        mockMvc.perform(multipart("/admin/modules/3/items").file(pdf)
                        .param("title", "Конспект")
                        .param("itemType", "MATERIAL_PDF")
                        .param("orderIndex", "2")
                        .with(csrf()))
                .andExpect(redirectedUrl("/admin/modules/3/items"));

        ArgumentCaptor<ModuleItemForm> captor = ArgumentCaptor.forClass(ModuleItemForm.class);
        verify(adminModuleService).createItem(eq(3L), captor.capture());
        assertEquals("materials/notes.pdf", captor.getValue().getAttachmentUrl());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void pdfIsAllowedOnlyForMaterial() throws Exception {
        mockMvc.perform(multipart("/admin/modules/3/items").file(pdf)
                        .param("title", "Урок")
                        .param("itemType", "THEORY")
                        .param("orderIndex", "2")
                        .with(csrf()))
                .andExpect(view().name("admin/item-form"))
                .andExpect(model().attributeHasErrors("itemForm"));

        verify(fileStorageService, never()).save(any(), any());
        verify(adminModuleService, never()).createItem(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void badPdfIsShownOnForm() throws Exception {
        when(fileStorageService.save(any(), eq("materials"))).thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не PDF"));

        mockMvc.perform(multipart("/admin/modules/3/items").file(pdf)
                        .param("title", "Конспект")
                        .param("itemType", "MATERIAL_PDF")
                        .param("orderIndex", "2")
                        .with(csrf()))
                .andExpect(view().name("admin/item-form"))
                .andExpect(model().attributeHasErrors("itemForm"));

        verify(adminModuleService, never()).createItem(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidItemReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/modules/3/items").with(csrf()).param("title", "").param("ritualFrequencyPerWeek", "9"))
                .andExpect(view().name("admin/item-form"))
                .andExpect(model().attributeHasFieldErrors("itemForm", "title", "itemType", "orderIndex", "ritualFrequencyPerWeek"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void diagnosticWithBadQuestionsIsRejected() throws Exception {
        mockMvc.perform(validItem("/admin/modules/3/items", "DIAGNOSTIC")
                        .param("diagnosticQuestions[0].text", "")
                        .param("diagnosticQuestions[0].options[0].text", "Да")
                        .param("diagnosticQuestions[0].options[0].score", "1")
                        .param("diagnosticQuestions[1].text", "Как вы спите?")
                        .param("diagnosticQuestions[1].options[0].text", "Хорошо")
                        .param("diagnosticQuestions[1].options[0].score", "2")
                        .param("diagnosticQuestions[1].options[1].text", "")
                        .param("diagnosticQuestions[1].options[1].score", "500"))
                .andExpect(view().name("admin/item-form"))
                .andExpect(model().attributeHasFieldErrorCode("itemForm", "diagnosticQuestions[0].text", "admin.diagnostic.validation.question"))
                .andExpect(model().attributeHasFieldErrorCode("itemForm", "diagnosticQuestions[0].options", "admin.diagnostic.validation.options"))
                .andExpect(model().attributeHasFieldErrorCode("itemForm", "diagnosticQuestions[1].options", "admin.diagnostic.validation.option"));

        verify(adminModuleService, never()).createItem(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void validDiagnosticIsCreated() throws Exception {
        when(adminModuleService.createItem(eq(3L), any())).thenReturn(item);

        mockMvc.perform(validItem("/admin/modules/3/items", "DIAGNOSTIC")
                        .param("diagnosticQuestions[0].text", "Как вы спите?")
                        .param("diagnosticQuestions[0].options[0].text", "Хорошо")
                        .param("diagnosticQuestions[0].options[0].score", "2")
                        .param("diagnosticQuestions[0].options[1].text", "Плохо")
                        .param("diagnosticQuestions[0].options[1].score", "0"))
                .andExpect(redirectedUrl("/admin/modules/3/items"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void itemEditFormShowsModulesAndTranslations() throws Exception {
        ModuleItemForm form = new ModuleItemForm();
        when(adminModuleService.toItemForm(20L)).thenReturn(form);
        when(adminTranslationService.getItemStatuses(3L)).thenReturn(Map.of("20", Map.of()));

        mockMvc.perform(get("/admin/items/20/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/item-form"))
                .andExpect(model().attribute("item", item))
                .andExpect(model().attribute("itemForm", form))
                .andExpect(model().attribute("modules", List.of(module, otherModule)))
                .andExpect(model().attribute("translationStatuses", Map.of()));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void itemIsUpdatedInSameModule() throws Exception {
        when(adminModuleService.updateItem(eq(20L), any())).thenReturn(item);

        mockMvc.perform(validItem("/admin/items/20", "THEORY"))
                .andExpect(redirectedUrl("/admin/items/20/edit"))
                .andExpect(flash().attributeExists("versionMessage"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void itemIsMovedToOtherModule() throws Exception {
        ModuleItem moved = new ModuleItem();
        moved.setId(20L);
        moved.setTitle("Урок");
        moved.setModule(otherModule);
        when(adminModuleService.updateItem(eq(20L), any())).thenReturn(moved);

        mockMvc.perform(validItem("/admin/items/20", "THEORY").param("moduleId", "4"))
                .andExpect(redirectedUrl("/admin/items/20/edit"))
                .andExpect(flash().attributeExists("versionMessage"));

        ArgumentCaptor<ModuleItemForm> captor = ArgumentCaptor.forClass(ModuleItemForm.class);
        verify(adminModuleService).updateItem(eq(20L), captor.capture());
        assertEquals(4L, captor.getValue().getModuleId());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void moveToForeignModuleIsRejected() throws Exception {
        when(adminModuleService.updateItem(eq(20L), any())).thenThrow(new IllegalArgumentException("other course"));

        mockMvc.perform(validItem("/admin/items/20", "THEORY").param("moduleId", "99"))
                .andExpect(view().name("admin/item-form"))
                .andExpect(model().attributeHasFieldErrorCode("itemForm", "moduleId", "admin.itemForm.moduleInvalid"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidItemUpdateReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/items/20").with(csrf()).param("title", ""))
                .andExpect(view().name("admin/item-form"))
                .andExpect(model().attribute("item", item));

        verify(adminModuleService, never()).updateItem(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void moduleIsMovedUpAndDown() throws Exception {
        when(adminModuleService.moveModule(3L, true)).thenReturn(module);
        when(adminModuleService.moveModule(3L, false)).thenReturn(module);

        mockMvc.perform(post("/admin/modules/3/move").with(csrf()).param("direction", "up"))
                .andExpect(redirectedUrl("/admin/courses/5/modules"))
                .andExpect(flash().attributeExists("moduleMessage"));

        mockMvc.perform(post("/admin/modules/3/move").with(csrf()).param("direction", "down"))
                .andExpect(redirectedUrl("/admin/courses/5/modules"))
                .andExpect(flash().attributeExists("moduleMessage"));

        verify(adminModuleService).moveModule(3L, true);
        verify(adminModuleService).moveModule(3L, false);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void itemIsMovedUpAndDown() throws Exception {
        when(adminModuleService.moveItem(20L, true)).thenReturn(item);

        mockMvc.perform(post("/admin/items/20/move").with(csrf()).param("direction", "up"))
                .andExpect(redirectedUrl("/admin/modules/3/items"))
                .andExpect(flash().attributeExists("itemMessage"));

        verify(adminModuleService).moveItem(20L, true);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidMoveDirectionGives400() throws Exception {
        mockMvc.perform(post("/admin/modules/3/move").with(csrf()).param("direction", "left"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/admin/items/20/move").with(csrf()).param("direction", "sideways"))
                .andExpect(status().isBadRequest());

        verify(adminModuleService, never()).moveModule(anyLong(), anyBoolean());
        verify(adminModuleService, never()).moveItem(anyLong(), anyBoolean());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void nonAdminCannotMoveModuleOrItem() throws Exception {
        mockMvc.perform(post("/admin/modules/3/move").with(csrf()).param("direction", "up"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/items/20/move").with(csrf()).param("direction", "down"))
                .andExpect(status().isForbidden());
    }
}
