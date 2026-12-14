package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.PracticeSubmissionView;
import org.test.esdp.exception.CourseAccessDeniedException;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.DiagnosticQuestion;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroRitual;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.QuizQuestion;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.DiagnosticService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.QuizService;
import org.test.esdp.service.RitualService;
import org.test.esdp.service.SupportService;
import org.test.esdp.service.TrainingService;
import org.test.esdp.service.UserService;
import org.test.esdp.service.VideoPositionService;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;


import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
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

@WebMvcTest(controllers = LessonController.class)
@Import(SecurityConfig.class)
class LessonControllerMvcTest {

    private static final String EMAIL = "student@test.local";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private AccessService accessService;
    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private ProgressService progressService;
    @MockitoBean
    private EnrollmentService enrollmentService;
    @MockitoBean
    private PracticeService practiceService;
    @MockitoBean
    private CuratorDashboardService curatorDashboardService;
    @MockitoBean
    private SupportService supportService;
    @MockitoBean
    private MarkdownService markdownService;
    @MockitoBean
    private ContentTranslationService contentTranslationService;
    @MockitoBean
    private DiagnosticService diagnosticService;
    @MockitoBean
    private RitualService ritualService;
    @MockitoBean
    private TrainingService trainingService;
    @MockitoBean
    private QuizService quizService;
    @MockitoBean
    private VideoPositionService videoPositionService;

    @MockitoBean
    protected RateLimitService rateLimitService;
    @MockitoBean
    protected CaptchaService captchaService;

    private User user;
    private Enrollment enrollment;
    private ModuleItem lesson;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail(EMAIL);
        user.setIsEmailVerified(true);

        Course course = Course.builder().title("Курс").build();
        course.setId(5L);

        Module module = new Module();
        module.setId(3L);
        module.setTitle("Модуль");
        module.setCourse(course);

        lesson = ModuleItem.builder()
                .module(module)
                .title("Урок")
                .content("Текст")
                .itemType(ModuleItem.ItemType.THEORY)
                .orderIndex(1)
                .build();
        lesson.setId(20L);

        enrollment = Enrollment.builder().user(user).course(course).build();
        enrollment.setId(7L);

        CourseStructure structure = new CourseStructure(course, List.of(new ModuleView(module, List.of(lesson), 1)));

        when(userService.getByEmail(EMAIL)).thenReturn(user);
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(courseService.getItem(20L)).thenReturn(lesson);
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));
        when(contentTranslationService.getTexts(any(), any())).thenReturn(new CourseTexts(ContentLanguage.RU, "Курс"));
        when(progressService.getProgressPercent(any(), any())).thenReturn(40);
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/learn/5/lessons/20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void studentWithAccessSeesLesson() throws Exception {
        mockMvc.perform(get("/learn/5/lessons/20"))
                .andExpect(status().isOk())
                .andExpect(view().name("lesson"))
                .andExpect(model().attribute("item", lesson))
                .andExpect(model().attribute("canComplete", true))
                .andExpect(model().attribute("progressPercent", 40));

        verify(progressService).markOpened(enrollment, lesson);
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void studentWithoutAccessGets403() throws Exception {
        doThrow(new CourseAccessDeniedException(5L)).when(accessService).checkAccess(user, 5L);

        mockMvc.perform(get("/learn/5/lessons/20"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("course-unavailable"));

        verify(progressService, never()).markOpened(any(), any());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void lessonFromAnotherCourseGets404() throws Exception {
        ModuleItem foreign = ModuleItem.builder().itemType(ModuleItem.ItemType.THEORY).build();
        foreign.setId(99L);
        when(courseService.getItem(99L)).thenReturn(foreign);

        mockMvc.perform(get("/learn/5/lessons/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void completeWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/learn/5/lessons/20/complete"))
                .andExpect(status().isForbidden());

        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void completeMarksLessonAndReturnsToIt() throws Exception {
        mockMvc.perform(post("/learn/5/lessons/20/complete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/learn/5/lessons/20"));

        verify(progressService).completeItem(enrollment, lesson);
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void trainingCannotBeCompletedManually() throws Exception {
        lesson.setItemType(ModuleItem.ItemType.NEURO_TRAINING);

        mockMvc.perform(post("/learn/5/lessons/20/complete").with(csrf()))
                .andExpect(status().isBadRequest());

        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void ritualCannotBeCompletedManually() throws Exception {
        lesson.setItemType(ModuleItem.ItemType.NEURO_RITUAL);
        when(ritualService.findByModuleItemId(20L)).thenReturn(Optional.of(new NeuroRitual()));

        mockMvc.perform(post("/learn/5/lessons/20/complete").with(csrf()))
                .andExpect(status().isBadRequest());

        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void practiceWithoutApprovedAnswerCannotBeCompleted() throws Exception {
        lesson.setItemType(ModuleItem.ItemType.PRACTICE);
        when(practiceService.getLast(7L, 20L)).thenReturn(Optional.of(
                PracticeSubmissionView.builder().status(PracticeSubmission.ReviewStatus.SUBMITTED).build()));

        mockMvc.perform(post("/learn/5/lessons/20/complete").with(csrf()))
                .andExpect(status().isBadRequest());

        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void practiceWithApprovedAnswerIsCompleted() throws Exception {
        lesson.setItemType(ModuleItem.ItemType.PRACTICE);
        when(practiceService.getLast(7L, 20L)).thenReturn(Optional.of(
                PracticeSubmissionView.builder().status(PracticeSubmission.ReviewStatus.APPROVED).build()));

        mockMvc.perform(post("/learn/5/lessons/20/complete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/learn/5/lessons/20"));

        verify(progressService).completeItem(enrollment, lesson);
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void quizWithQuestionsCannotBeCompletedManually() throws Exception {
        lesson.setItemType(ModuleItem.ItemType.CONTROL);
        when(quizService.getQuestions(20L)).thenReturn(List.of(new QuizQuestion()));

        mockMvc.perform(post("/learn/5/lessons/20/complete").with(csrf()))
                .andExpect(status().isBadRequest());

        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void diagnosticWithQuestionsCannotBeCompletedManually() throws Exception {
        lesson.setItemType(ModuleItem.ItemType.DIAGNOSTIC);
        when(diagnosticService.getQuestions(20L)).thenReturn(List.of(new DiagnosticQuestion()));

        mockMvc.perform(post("/learn/5/lessons/20/complete").with(csrf()))
                .andExpect(status().isBadRequest());

        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void videoPositionIsSaved() throws Exception {
        mockMvc.perform(post("/learn/5/lessons/20/position").param("seconds", "90").with(csrf()))
                .andExpect(status().isNoContent());

        verify(videoPositionService).savePosition(user, 5L, 20L, 90);
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void negativeVideoPositionGets400() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST))
                .when(videoPositionService).savePosition(user, 5L, 20L, -5);

        mockMvc.perform(post("/learn/5/lessons/20/position").param("seconds", "-5").with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void diagnosticAnswersAreSent() throws Exception {
        mockMvc.perform(post("/learn/5/lessons/20/diagnostic")
                        .param("q1", "13")
                        .param("q2", "22")
                        .param("other", "5")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/learn/5/lessons/20"));

        verify(diagnosticService).submitTest(user, 5L, 20L, Map.of(1L, 13L, 2L, 22L));
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void diagnosticWithMissingAnswerReturnsToRetake() throws Exception {
        doThrow(new IllegalArgumentException("Ответьте на все вопросы"))
                .when(diagnosticService).submitTest(eq(user), eq(5L), eq(20L), any());

        mockMvc.perform(post("/learn/5/lessons/20/diagnostic").param("q1", "13").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/learn/5/lessons/20?retake=true"))
                .andExpect(flash().attribute("diagnosticError", "Ответьте на все вопросы"));
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void trainingResultIsSaved() throws Exception {
        mockMvc.perform(post("/learn/5/lessons/20/training")
                        .param("timeMs", "4500")
                        .param("mistakes", "3")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/learn/5/lessons/20"));

        verify(trainingService).saveResult(user, 5L, 20L, 4500, 3);
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void trainingWithoutAccessGets403() throws Exception {
        doThrow(new CourseAccessDeniedException(5L)).when(accessService).checkAccess(user, 5L);

        mockMvc.perform(post("/learn/5/lessons/20/training")
                        .param("timeMs", "4500")
                        .param("mistakes", "3")
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(trainingService, never()).saveResult(any(), any(), any(), anyInt(), anyInt());
    }

    @Test
    @WithMockUser(username = EMAIL, roles = "STUDENT")
    void ritualIsMarkedDoneAndLessonCompleted() throws Exception {
        NeuroRitual ritual = NeuroRitual.builder().moduleItem(lesson).title("Дыхание").build();
        ritual.setId(10L);
        when(ritualService.getById(10L)).thenReturn(ritual);

        mockMvc.perform(post("/learn/5/rituals/10/done").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/learn/5/lessons/20"));

        verify(ritualService).markDone(user, 10L);
        verify(progressService).completeItem(enrollment, lesson);
    }

    @TestConfiguration
    static class NoTemplateConfig {

        @Bean
        InternalResourceViewResolver noTemplateViewResolver() {
            InternalResourceViewResolver resolver = new InternalResourceViewResolver();
            resolver.setOrder(Ordered.HIGHEST_PRECEDENCE);
            return resolver;
        }
    }
}
