package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.service.FileStorageService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminContentImageController.class)
class AdminContentImageControllerTest extends ControllerTestBase {

    @MockitoBean
    private FileStorageService fileStorageService;

    private final MockMultipartFile png = new MockMultipartFile("file", "photo.png", "image/png",
            new byte[]{(byte) 137, 'P', 'N', 'G', 13, 10, 26, 10});

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void adminUploadsImageAndGetsLocation() throws Exception {
        when(fileStorageService.save(any(MultipartFile.class), eq("content")))
                .thenReturn("content/0f8fad5b-d9cb-469f-a165-70867728950e.png");

        mockMvc.perform(multipart("/admin/content-images").file(png).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("/uploads/content/0f8fad5b-d9cb-469f-a165-70867728950e.png"))
                .andExpect(header().exists("Content-Security-Policy"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void wrongFileGetsErrorWithStatus() throws Exception {
        when(fileStorageService.save(any(MultipartFile.class), eq("content")))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недопустимый тип"));

        mockMvc.perform(multipart("/admin/content-images").file(png).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Недопустимый тип"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void bigFileGetsPayloadTooLarge() throws Exception {
        when(fileStorageService.save(any(MultipartFile.class), eq("content")))
                .thenThrow(new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "5 МБ"));

        mockMvc.perform(multipart("/admin/content-images").file(png).with(csrf()))
                .andExpect(status().isPayloadTooLarge());
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentCannotUpload() throws Exception {
        mockMvc.perform(multipart("/admin/content-images").file(png).with(csrf()))
                .andExpect(status().isForbidden());

        verify(fileStorageService, never()).save(any(MultipartFile.class), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void uploadWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(multipart("/admin/content-images").file(png))
                .andExpect(status().isForbidden());

        verify(fileStorageService, never()).save(any(MultipartFile.class), any());
    }
}
