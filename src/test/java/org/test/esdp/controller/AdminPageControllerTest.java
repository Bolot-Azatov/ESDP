package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.SitePageForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.SitePageService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminPageController.class)
class AdminPageControllerTest extends ControllerTestBase {

    @MockitoBean
    private SitePageService sitePageService;
    @MockitoBean
    private FileStorageService fileStorageService;

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentCannotOpenPages() throws Exception {
        mockMvc.perform(get("/admin/pages"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void pagesAreListed() throws Exception {
        when(sitePageService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin/pages"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/pages"))
                .andExpect(model().attributeExists("pages"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void editFormIsOpenedInChosenLanguage() throws Exception {
        SitePageForm form = new SitePageForm();
        form.setTitle("Ачык оферта");
        when(sitePageService.getForm("legal-offer", ContentLanguage.KY)).thenReturn(form);

        mockMvc.perform(get("/admin/pages/legal-offer").param("lang", "ky"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/page-form"))
                .andExpect(model().attribute("pageForm", form))
                .andExpect(model().attribute("pageLang", "ky"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void pageIsSavedAndRedirectsBack() throws Exception {
        mockMvc.perform(post("/admin/pages/about").with(csrf())
                        .param("lang", "en")
                        .param("title", "About")
                        .param("content", "<p>Text</p>"))
                .andExpect(redirectedUrl("/admin/pages/about?lang=en"));

        verify(sitePageService).save(eq("about"), eq(ContentLanguage.EN), any(SitePageForm.class));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void expertPhotoIsUploadedAndOldPhotoDeleted() throws Exception {
        SitePageForm current = new SitePageForm();
        current.setImageUrl("/uploads/covers/old.jpg");
        when(sitePageService.getForm("expert", ContentLanguage.RU)).thenReturn(current);
        when(fileStorageService.save(any(), eq("covers"))).thenReturn("covers/new.jpg");
        MockMultipartFile photo = new MockMultipartFile("photoFile", "photo.jpg", "image/jpeg", new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/admin/pages/expert").file(photo).with(csrf())
                        .param("title", "Зарина Осмоналиева"))
                .andExpect(redirectedUrl("/admin/pages/expert?lang=ru"));

        ArgumentCaptor<SitePageForm> captor = ArgumentCaptor.forClass(SitePageForm.class);
        verify(sitePageService).save(eq("expert"), eq(ContentLanguage.RU), captor.capture());
        assertEquals("/uploads/covers/new.jpg", captor.getValue().getImageUrl());
        verify(fileStorageService).delete("/uploads/covers/old.jpg");
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void blankTitleIsRejected() throws Exception {
        mockMvc.perform(post("/admin/pages/about").with(csrf())
                        .param("title", " ")
                        .param("content", "<p>Text</p>"))
                .andExpect(view().name("admin/page-form"))
                .andExpect(model().attributeHasFieldErrors("pageForm", "title"));

        verify(sitePageService, never()).save(any(), any(), any());
    }
}
