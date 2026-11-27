package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Order;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.AdminCourseService;
import org.test.esdp.service.AdminTranslationService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminCourseController.class)
class AdminModelAdviceTest extends ControllerTestBase {

    @MockitoBean
    private AdminCourseService adminCourseService;
    @MockitoBean
    private AdminTranslationService adminTranslationService;
    @MockitoBean
    private FileStorageService fileStorageService;
    @MockitoBean
    private MarkdownService markdownService;
    @MockitoBean
    private OrderRepository orderRepository;
    @MockitoBean
    private CorporateRequestRepository corporateRequestRepository;

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void menuCountersAreAddedOnAdminPages() throws Exception {
        when(adminCourseService.getCourses(0, 20)).thenReturn(new PageImpl<>(List.of()));
        when(orderRepository.countByStatus(Order.OrderStatus.PENDING)).thenReturn(4L);
        when(corporateRequestRepository.countByStatus(CorporateRequest.Status.NEW)).thenReturn(2L);

        mockMvc.perform(get("/admin/courses"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("adminPendingOrdersCount", 4L))
                .andExpect(model().attribute("adminNewCorporateCount", 2L));
    }
}