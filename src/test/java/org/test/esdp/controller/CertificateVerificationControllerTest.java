package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.CertificateVerificationView;
import org.test.esdp.service.CertificateVerificationService;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = CertificateVerificationController.class)
class CertificateVerificationControllerTest extends ControllerTestBase {

    @MockitoBean
    private CertificateVerificationService certificateVerificationService;

    @Test
    void realCertificateIsShown() throws Exception {
        CertificateVerificationView view = new CertificateVerificationView("Айбек Осмонов", "Нейрофитнес", "05.11.2026");
        when(certificateVerificationService.findByCode(eq("abc123"), any())).thenReturn(Optional.of(view));

        mockMvc.perform(get("/certificates/verify/abc123"))
                .andExpect(status().isOk())
                .andExpect(view().name("certificate-verification"))
                .andExpect(model().attribute("certificate", view));
    }

    @Test
    void unknownCodeShowsPageWithoutCertificate() throws Exception {
        when(certificateVerificationService.findByCode(eq("fake"), any())).thenReturn(Optional.empty());

        mockMvc.perform(get("/certificates/verify/fake"))
                .andExpect(status().isOk())
                .andExpect(view().name("certificate-verification"))
                .andExpect(model().attributeDoesNotExist("certificate"));
    }
}
