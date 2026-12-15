package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.ImageVariantResult;
import org.test.esdp.service.ImageVariantService;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminImageVariantController.class)
class AdminImageVariantControllerTest extends ControllerTestBase {

    @MockitoBean
    private ImageVariantService imageVariantService;

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void adminStartsVariantCreation() throws Exception {
        when(imageVariantService.createMissingVariants()).thenReturn(new ImageVariantResult(3, 4));

        mockMvc.perform(post("/admin/image-variants").with(csrf()))
                .andExpect(redirectedUrl("/admin"))
                .andExpect(flash().attributeExists("variantsMessage"));

        verify(imageVariantService).createMissingVariants();
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentCannotStartVariantCreation() throws Exception {
        mockMvc.perform(post("/admin/image-variants").with(csrf()))
                .andExpect(status().isForbidden());

        verify(imageVariantService, never()).createMissingVariants();
    }
}
