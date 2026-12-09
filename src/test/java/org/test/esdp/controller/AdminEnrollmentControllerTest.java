package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.test.esdp.dto.EnrollmentAdminView;
import org.test.esdp.dto.GrantAccessForm;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.service.CompanyService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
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

@WebMvcTest(controllers = AdminEnrollmentController.class)
class AdminEnrollmentControllerTest extends ControllerTestBase {

    @MockitoBean
    private EnrollmentService enrollmentService;
    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private CompanyService companyService;

    private Course course;
    private Page<EnrollmentAdminView> page;
    private List<User> curators;

    @BeforeEach
    void setUp() {
        course = Course.builder().title("Нейрофитнес").accessDurationDays(180).build();
        course.setId(5L);
        page = new PageImpl<>(List.of());
        curators = List.of(user(2L, CURATOR));
        when(courseService.findAllForAdmin()).thenReturn(List.of(course));
        when(enrollmentService.findForAdmin(any(), anyInt())).thenReturn(page);
        when(userService.findCurators()).thenReturn(curators);
    }

    private MockHttpServletRequestBuilder grant(String email) {
        return post("/admin/enrollments").with(csrf())
                .param("email", email)
                .param("courseId", "5")
                .param("days", "30")
                .param("sourceType", "GIFT");
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentCannotGrantAccess() throws Exception {
        mockMvc.perform(grant(STUDENT))
                .andExpect(status().isForbidden());

        verify(enrollmentService, never()).grantManual(anyString(), anyLong(), anyInt(), any(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void pageHasEnrollmentsCoursesAndCurators() throws Exception {
        when(enrollmentService.findForAdmin(5L, 1)).thenReturn(page);

        GrantAccessForm form = (GrantAccessForm) mockMvc.perform(get("/admin/enrollments").param("courseId", "5").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/enrollments"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("courses", List.of(course)))
                .andExpect(model().attribute("selectedCourseId", 5L))
                .andExpect(model().attribute("curators", curators))
                .andReturn().getModelAndView().getModel().get("grantAccessForm");

        assertEquals(5L, form.getCourseId());
        assertEquals(180, form.getDays());
        assertEquals(Enrollment.SourceType.MANUAL, form.getSourceType());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void withoutCoursesFormIsEmpty() throws Exception {
        when(courseService.findAllForAdmin()).thenReturn(List.of());

        GrantAccessForm form = (GrantAccessForm) mockMvc.perform(get("/admin/enrollments"))
                .andExpect(status().isOk())
                .andReturn().getModelAndView().getModel().get("grantAccessForm");

        assertNull(form.getCourseId());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void accessIsGranted() throws Exception {
        mockMvc.perform(grant(STUDENT))
                .andExpect(redirectedUrl("/admin/enrollments"))
                .andExpect(flash().attributeExists("grantSuccess"));

        verify(enrollmentService).grantManual(STUDENT, 5L, 30, Enrollment.SourceType.GIFT, null);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void unknownEmailIsShownOnForm() throws Exception {
        doThrow(new UsernameNotFoundException("none")).when(enrollmentService)
                .grantManual("none@test.local", 5L, 30, Enrollment.SourceType.GIFT, null);

        mockMvc.perform(grant("none@test.local"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/enrollments"))
                .andExpect(model().attributeHasFieldErrorCode("grantAccessForm", "email", "user.notFound"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void wrongSourceIsShownOnForm() throws Exception {
        doThrow(new IllegalArgumentException("source")).when(enrollmentService)
                .grantManual(STUDENT, 5L, 30, Enrollment.SourceType.GIFT, null);

        mockMvc.perform(grant(STUDENT))
                .andExpect(model().attributeHasFieldErrorCode("grantAccessForm", "sourceType", "source.invalid"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void corporateAccessWithoutCompanyIsRejected() throws Exception {
        mockMvc.perform(post("/admin/enrollments").with(csrf())
                        .param("email", STUDENT)
                        .param("courseId", "5")
                        .param("days", "30")
                        .param("sourceType", "CORPORATE")
                        .param("companyName", " "))
                .andExpect(view().name("admin/enrollments"))
                .andExpect(model().attributeHasFieldErrorCode("grantAccessForm", "companyName", "company.required"));

        verify(enrollmentService, never()).grantManual(anyString(), anyLong(), anyInt(), any(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void corporateAccessIsGrantedWithCompany() throws Exception {
        mockMvc.perform(post("/admin/enrollments").with(csrf())
                        .param("email", STUDENT)
                        .param("courseId", "5")
                        .param("days", "30")
                        .param("sourceType", "CORPORATE")
                        .param("companyName", "ООО Альфа"))
                .andExpect(redirectedUrl("/admin/enrollments"));

        verify(enrollmentService).grantManual(STUDENT, 5L, 30, Enrollment.SourceType.CORPORATE, "ООО Альфа");
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidFormIsNotSent() throws Exception {
        mockMvc.perform(post("/admin/enrollments").with(csrf()).param("email", "bad").param("days", "0"))
                .andExpect(view().name("admin/enrollments"))
                .andExpect(model().attributeHasFieldErrors("grantAccessForm", "email", "courseId", "days", "sourceType"));

        verify(enrollmentService, never()).grantManual(anyString(), anyLong(), anyInt(), any(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void accessIsBlockedOrUnblocked() throws Exception {
        mockMvc.perform(post("/admin/enrollments/7/toggle").with(csrf()))
                .andExpect(redirectedUrl("/admin/enrollments"))
                .andExpect(flash().attributeExists("enrollmentSuccess"));

        verify(enrollmentService).toggleBlocked(7L);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void toggleUnknownEnrollmentShowsError() throws Exception {
        doThrow(new IllegalArgumentException("none")).when(enrollmentService).toggleBlocked(7L);

        mockMvc.perform(post("/admin/enrollments/7/toggle").with(csrf()))
                .andExpect(flash().attributeExists("enrollmentError"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void toggleExpiredEnrollmentShowsError() throws Exception {
        doThrow(new IllegalStateException("expired")).when(enrollmentService).toggleBlocked(7L);

        mockMvc.perform(post("/admin/enrollments/7/toggle").with(csrf()))
                .andExpect(flash().attributeExists("enrollmentError"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void curatorIsAssigned() throws Exception {
        mockMvc.perform(post("/admin/enrollments/7/curator").with(csrf()).param("curatorId", "2"))
                .andExpect(redirectedUrl("/admin/enrollments"))
                .andExpect(flash().attributeExists("enrollmentSuccess"));

        verify(enrollmentService).assignCurator(7L, 2L);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void curatorIsRemoved() throws Exception {
        mockMvc.perform(post("/admin/enrollments/7/curator").with(csrf()))
                .andExpect(flash().attributeExists("enrollmentSuccess"));

        verify(enrollmentService).assignCurator(7L, null);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void wrongCuratorShowsError() throws Exception {
        doThrow(new IllegalArgumentException("not curator")).when(enrollmentService).assignCurator(7L, 3L);

        mockMvc.perform(post("/admin/enrollments/7/curator").with(csrf()).param("curatorId", "3"))
                .andExpect(flash().attributeExists("enrollmentError"));
    }
}
