package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.dto.CuratorDashboardView;
import org.test.esdp.dto.StudentCardView;
import org.test.esdp.dto.StudentRow;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.CuratorStudentService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;


import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(CuratorController.class)
@Import(SecurityConfig.class)
class CuratorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CuratorDashboardService curatorDashboardService;

    @MockitoBean
    private CuratorStudentService curatorStudentService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PracticeService practiceService;

    @MockitoBean
    protected RateLimitService rateLimitService;
    @MockitoBean
    protected CaptchaService captchaService;

    @Test
    @WithMockUser(username = "curator@test.local", roles = "CURATOR")
    void dashboardReturnsCorrectViewAndModel() throws Exception {
        User curator = new User();
        curator.setId(2L);
        curator.setEmail("curator@test.local");
        curator.setRole(User.Role.CURATOR);

        when(userService.getByEmail("curator@test.local")).thenReturn(curator);
        when(curatorDashboardService.getDashboard(curator))
                .thenReturn(new CuratorDashboardView(5, 2, 1, List.of(), List.of(), false));
        when(curatorDashboardService.countWaitingSubmissions(curator)).thenReturn(2L);
        when(curatorDashboardService.countWaitingQuestions(curator)).thenReturn(1L);

        mockMvc.perform(get("/curator"))
                .andExpect(status().isOk())
                .andExpect(view().name("curator/dashboard"))
                .andExpect(model().attributeExists("dashboard"))
                .andExpect(model().attribute("curatorWaitingSubmissions", 2L))
                .andExpect(model().attribute("curatorWaitingQuestions", 1L));
    }

    @Test
    @WithMockUser(username = "curator@test.local", roles = "CURATOR")
    void studentsListReturnsStudentsView() throws Exception {
        User curator = new User();
        curator.setId(2L);
        curator.setEmail("curator@test.local");
        curator.setRole(User.Role.CURATOR);

        when(userService.getByEmail("curator@test.local")).thenReturn(curator);
        when(curatorStudentService.getStudents(eq(curator), eq(0), eq(20)))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/curator/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("curator/students"))
                .andExpect(model().attributeExists("page", "students", "isAdmin"));
    }

    @Test
    @WithMockUser(username = "curator@test.local", roles = "CURATOR")
    void studentCardReturnsStudentCardView() throws Exception {
        User curator = new User();
        curator.setId(2L);
        curator.setEmail("curator@test.local");
        curator.setRole(User.Role.CURATOR);

        when(userService.getByEmail("curator@test.local")).thenReturn(curator);
        StudentCardView card = new StudentCardView("Иван Иванов", "ivan@test.local", null, "Курс", 50, LocalDateTime.now() , Enrollment.Status.ACTIVE, List.of(), List.of(), List.of(), List.of());
        when(curatorStudentService.getStudentCard(curator, 15L)).thenReturn(card);

        mockMvc.perform(get("/curator/students/15"))
                .andExpect(status().isOk())
                .andExpect(view().name("curator/student-card"))
                .andExpect(model().attributeExists("card"));
    }
}