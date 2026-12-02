package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;
import org.test.esdp.dto.CorporateCompanyView;
import org.test.esdp.dto.CorporateEmployeeRow;
import org.test.esdp.service.CorporateReportService;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminCorporateReportController.class)
class AdminCorporateReportControllerTest extends ControllerTestBase {

    @MockitoBean
    private CorporateReportService corporateReportService;

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentCannotOpenReport() throws Exception {
        mockMvc.perform(get("/admin/corporate-clients"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void companiesAreShown() throws Exception {
        List<CorporateCompanyView> companies = List.of(new CorporateCompanyView("Альфа", 3, 40));
        when(corporateReportService.getCompanies()).thenReturn(companies);

        mockMvc.perform(get("/admin/corporate-clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/corporate-clients"))
                .andExpect(model().attribute("companies", companies));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void companyReportIsShown() throws Exception {
        List<CorporateEmployeeRow> rows = List.of();
        when(corporateReportService.getEmployees("Альфа")).thenReturn(rows);

        mockMvc.perform(get("/admin/corporate-clients/report").param("company", "Альфа"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/corporate-report"))
                .andExpect(model().attribute("company", "Альфа"))
                .andExpect(model().attribute("rows", rows));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void csvIsDownloadedWithBom() throws Exception {
        List<CorporateEmployeeRow> rows = List.of();
        when(corporateReportService.getEmployees("Альфа")).thenReturn(rows);
        when(corporateReportService.toCsv(rows)).thenReturn("\"Сотрудник\"\r\n");

        MvcResult result = mockMvc.perform(get("/admin/corporate-clients/csv").param("company", "Альфа"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"corporate-report.csv\""))
                .andReturn();

        String body = new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        assertEquals("\uFEFF\"Сотрудник\"\r\n", body);
    }
}
