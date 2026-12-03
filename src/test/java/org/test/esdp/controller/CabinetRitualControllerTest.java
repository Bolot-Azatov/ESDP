package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.RitualWeekView;
import org.test.esdp.exception.CourseAccessDeniedException;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroRitual;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.RitualService;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = CabinetRitualController.class)
class CabinetRitualControllerTest extends ControllerTestBase {

    @MockitoBean
    private RitualService ritualService;
    @MockitoBean
    private AccessService accessService;
    @MockitoBean
    private EnrollmentService enrollmentService;
    @MockitoBean
    private ProgressService progressService;
    @MockitoBean
    private MarkdownService markdownService;
    @MockitoBean
    private CourseService courseService;

    private User student;
    private NeuroRitual ritual;
    private ModuleItem item;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        Course course = Course.builder().title("Курс").build();
        course.setId(5L);
        Module module = new Module();
        module.setCourse(course);
        item = ModuleItem.builder().module(module).title("Ритуал").itemType(ModuleItem.ItemType.NEURO_RITUAL).orderIndex(1).build();
        item.setId(20L);
        ritual = NeuroRitual.builder().moduleItem(item).build();
        ritual.setId(10L);

        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(ritualService.getById(10L)).thenReturn(ritual);
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet/rituals"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void weekSummaryIsShown() throws Exception {
        List<RitualWeekView> week = List.of(RitualWeekView.builder().ritualId(10L).title("Дыхание").build());
        when(ritualService.getWeekSummary(student)).thenReturn(week);

        mockMvc.perform(get("/cabinet/rituals"))
                .andExpect(status().isOk())
                .andExpect(view().name("cabinet/rituals"))
                .andExpect(model().attribute("rituals", week));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void markDoneSavesRitualAndCompletesLesson() throws Exception {
        Enrollment enrollment = Enrollment.builder().user(student).build();
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));

        mockMvc.perform(post("/cabinet/rituals/10/done").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cabinet/rituals"));

        verify(accessService).checkAccess(student, 5L);
        verify(courseService).getVisibleItem(5L, 20L);
        verify(ritualService).markDone(student, 10L);
        verify(progressService).completeItem(enrollment, item);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void markDoneWithoutEnrollmentDoesNotTouchProgress() throws Exception {
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/cabinet/rituals/10/done").with(csrf()))
                .andExpect(status().is3xxRedirection());

        verify(ritualService).markDone(student, 10L);
        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void markDoneWithoutAccessGets403() throws Exception {
        doThrow(new CourseAccessDeniedException(5L)).when(accessService).checkAccess(student, 5L);

        mockMvc.perform(post("/cabinet/rituals/10/done").with(csrf()))
                .andExpect(status().isForbidden());

        verify(ritualService, never()).markDone(any(), any());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void ritualFromHiddenModuleCannotBeMarked() throws Exception {
        when(courseService.getVisibleItem(5L, 20L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Урок не найден в этом курсе"));

        mockMvc.perform(post("/cabinet/rituals/10/done").with(csrf()))
                .andExpect(status().isNotFound());

        verify(ritualService, never()).markDone(any(), any());
        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void markDoneWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/cabinet/rituals/10/done"))
                .andExpect(status().isForbidden());

        verify(ritualService, never()).markDone(any(), any());
    }
}
