package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.AdminDashboardStats;
import org.test.esdp.dto.RevenueCourseRow;
import org.test.esdp.dto.RevenueMonthComparison;
import org.test.esdp.dto.RevenueMonthRow;
import org.test.esdp.model.FeedbackMessage;
import org.test.esdp.service.AdminDashboardService;
import org.test.esdp.service.FeedbackService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.RevenueService;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = {
        AdminDashboardController.class,
        AdminFeedbackController.class,
        AdminRevenueController.class,
        AdminMarkdownController.class
})
class AdminPagesControllerTest extends ControllerTestBase {

    @MockitoBean
    private AdminDashboardService adminDashboardService;
    @MockitoBean
    private RevenueService revenueService;
    @MockitoBean
    private FeedbackService feedbackService;
    @MockitoBean
    private MarkdownService markdownService;

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentGets403() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/stats/revenue"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void curatorGets403() throws Exception {
        mockMvc.perform(get("/admin/feedback"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void dashboardShowsStatsAndMonthComparison() throws Exception {
        AdminDashboardStats stats = mock(AdminDashboardStats.class);
        RevenueMonthComparison comparison = mock(RevenueMonthComparison.class);
        when(adminDashboardService.getStats()).thenReturn(stats);
        when(revenueService.getMonthComparison()).thenReturn(comparison);

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute("stats", stats))
                .andExpect(model().attribute("monthComparison", comparison));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void feedbackMessagesArePaged() throws Exception {
        FeedbackMessage message = new FeedbackMessage();
        Page<FeedbackMessage> page = new PageImpl<>(List.of(message));
        when(feedbackService.findPage(2, 20)).thenReturn(page);

        mockMvc.perform(get("/admin/feedback").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/feedback"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("messages", List.of(message)));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void revenueShowsMonthsTotalAndCourses() throws Exception {
        List<RevenueMonthRow> months = List.of(mock(RevenueMonthRow.class));
        RevenueMonthRow total = mock(RevenueMonthRow.class);
        List<RevenueCourseRow> courses = List.of(mock(RevenueCourseRow.class));
        when(revenueService.getMonthly()).thenReturn(months);
        when(revenueService.getTotal(months)).thenReturn(total);
        when(revenueService.getByCourse()).thenReturn(courses);

        mockMvc.perform(get("/admin/stats/revenue"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/revenue"))
                .andExpect(model().attribute("months", months))
                .andExpect(model().attribute("total", total))
                .andExpect(model().attribute("courses", courses));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void markdownPreviewReturnsHtml() throws Exception {
        when(markdownService.toHtml("**жирный**")).thenReturn("<p><strong>жирный</strong></p>");

        mockMvc.perform(post("/admin/markdown/preview").with(csrf()).param("text", "**жирный**"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string("<p><strong>жирный</strong></p>"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void markdownPreviewWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/admin/markdown/preview").param("text", "x"))
                .andExpect(status().isForbidden());
    }
}
