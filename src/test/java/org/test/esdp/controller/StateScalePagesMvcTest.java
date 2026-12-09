package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.dto.CourseText;
import org.test.esdp.dto.ProgressSummary;
import org.test.esdp.dto.StateComparisonView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.StateScale;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.ProgressSummaryService;
import org.test.esdp.service.StateService;
import org.test.esdp.service.UserService;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {CabinetStateController.class, CabinetProgressController.class})
@Import(SecurityConfig.class)
@WithMockUser(username = "student@test.local", roles = "STUDENT")
class StateScalePagesMvcTest {

    private static final String SCALE_TEXT = "по шкале от " + StateScale.MIN + " до " + StateScale.MAX;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private PracticeService practiceService;
    @MockitoBean
    private CuratorDashboardService curatorDashboardService;
    @MockitoBean
    private StateService stateService;
    @MockitoBean
    private AccessService accessService;
    @MockitoBean
    private ProgressSummaryService progressSummaryService;
    @MockitoBean
    private ContentTranslationService contentTranslationService;
    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    protected RateLimitService rateLimitService;
    @MockitoBean
    protected CaptchaService captchaService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");
        user.setFirstName("Тест");
        user.setLastName("Ученик");
        user.setRole(User.Role.STUDENT);
        user.setIsEmailVerified(true);

        when(userService.getByEmail("student@test.local")).thenReturn(user);
        when(stateService.getToday(user)).thenReturn(Optional.empty());
        when(stateService.getWeekComparison(user)).thenReturn(new StateComparisonView(null, null));
        when(stateService.getHistory(eq(user), anyInt(), anyInt())).thenReturn(Page.empty(PageRequest.of(0, 30)));
    }

    @Test
    void statePageTakesScaleBoundsFromOnePlace() throws Exception {
        mockMvc.perform(get("/cabinet/state"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "min=\"" + StateScale.MIN + "\" max=\"" + StateScale.MAX + "\"")))
                .andExpect(content().string(containsString("value=\"" + StateScale.MIDDLE + "\"")))
                .andExpect(content().string(containsString(SCALE_TEXT)))
                .andExpect(content().string(not(containsString("{0}"))));
    }

    @Test
    void valueOutsideScaleIsRejectedWithScaleBounds() throws Exception {
        mockMvc.perform(post("/cabinet/state").with(csrf())
                        .param("energyLevel", String.valueOf(StateScale.MAX + 1))
                        .param("mentalClarity", String.valueOf(StateScale.MIDDLE))
                        .param("stressLevel", String.valueOf(StateScale.MIDDLE))
                        .param("sleepQuality", String.valueOf(StateScale.MIDDLE)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "Оценка должна быть от " + StateScale.MIN + " до " + StateScale.MAX)));

        verify(stateService, never()).saveToday(any(), any());
    }

    @Test
    void progressPageShowsStateOnTheSameScale() throws Exception {
        Course course = new Course();
        course.setId(3L);
        course.setTitle("Мозг без стресса");
        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(enrollment));
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of(3L,
                new CourseText("Мозг без стресса", null, null, null, null, null, null, null, null, null)));
        when(progressSummaryService.build(user, 3L)).thenReturn(ProgressSummary.builder()
                .stateFirst(6.0)
                .stateCurrent(7.5)
                .build());

        mockMvc.perform(get("/cabinet/progress"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(SCALE_TEXT)))
                .andExpect(content().string(containsString("7,5 из " + StateScale.MAX)))
                .andExpect(content().string(not(containsString("{1}"))));
    }
}
