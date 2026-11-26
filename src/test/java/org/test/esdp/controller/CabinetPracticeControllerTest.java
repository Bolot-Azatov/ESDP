package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.StudentPracticeRowView;
import org.test.esdp.dto.StudentPracticeStatsView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = CabinetPracticeController.class)
class CabinetPracticeControllerTest extends ControllerTestBase {

    @MockitoBean
    private AccessService accessService;

    private User student;
    private Course course;
    private StudentPracticeRowView row;
    private Page<StudentPracticeRowView> page;
    private StudentPracticeStatsView stats;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        course = Course.builder().title("Курс").build();
        course.setId(5L);
        row = StudentPracticeRowView.builder().submissionId(9L).itemTitle("Практика").build();
        page = new PageImpl<>(List.of(row));
        stats = StudentPracticeStatsView.builder().totalCount(1).approvedCount(1).build();

        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(Enrollment.builder().course(course).build()));
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet/practices"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void allPracticesAreShownWithoutFilter() throws Exception {
        when(practiceService.getStudentPractices(student, null, null, 0, 20)).thenReturn(page);
        when(practiceService.getStudentStats(student, null)).thenReturn(stats);

        mockMvc.perform(get("/cabinet/practices"))
                .andExpect(status().isOk())
                .andExpect(view().name("cabinet/practices"))
                .andExpect(model().attribute("practices", List.of(row)))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("selectedStatus", ""))
                .andExpect(model().attribute("courses", List.of(course)))
                .andExpect(model().attribute("stats", stats))
                .andExpect(model().attribute("statuses", List.of(
                        PracticeSubmission.ReviewStatus.SUBMITTED,
                        PracticeSubmission.ReviewStatus.REVISION_NEEDED,
                        PracticeSubmission.ReviewStatus.APPROVED)));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void filterByStatusAndCourse() throws Exception {
        when(practiceService.getStudentPractices(student, 5L, PracticeSubmission.ReviewStatus.APPROVED, 1, 20)).thenReturn(page);

        mockMvc.perform(get("/cabinet/practices")
                        .param("status", "APPROVED")
                        .param("courseId", "5")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedStatus", "APPROVED"))
                .andExpect(model().attribute("selectedCourseId", 5L));

        verify(practiceService).getStudentStats(student, 5L);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void unknownStatusShowsAllPractices() throws Exception {
        when(practiceService.getStudentPractices(eq(student), isNull(), isNull(), anyInt(), anyInt())).thenReturn(page);

        mockMvc.perform(get("/cabinet/practices").param("status", "WRONG"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedStatus", ""));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void blankStatusShowsAllPractices() throws Exception {
        when(practiceService.getStudentPractices(eq(student), isNull(), isNull(), anyInt(), anyInt())).thenReturn(page);

        mockMvc.perform(get("/cabinet/practices").param("status", " "))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedStatus", ""));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void detailShowsReviewAndMarksItViewed() throws Exception {
        when(practiceService.getStudentPracticeDetail(9L, student)).thenReturn(row);

        mockMvc.perform(get("/cabinet/practices/9"))
                .andExpect(status().isOk())
                .andExpect(view().name("cabinet/_practice-detail"))
                .andExpect(model().attribute("practice", row));

        verify(practiceService).markFeedbackAsViewed(9L, student);
    }
}
