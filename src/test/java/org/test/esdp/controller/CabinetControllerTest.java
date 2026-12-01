package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.MyCourseView;
import org.test.esdp.dto.StudentPracticeStatsView;
import org.test.esdp.dto.TodayTaskView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.SupportService;
import org.test.esdp.service.TodayService;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = CabinetController.class)
class CabinetControllerTest extends ControllerTestBase {

    @MockitoBean
    private AccessService accessService;
    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private ProgressService progressService;
    @MockitoBean
    private ContentTranslationService contentTranslationService;
    @MockitoBean
    private TodayService todayService;
    @MockitoBean
    private SupportService supportService;

    private User student;
    private Course course;
    private Enrollment enrollment;
    private ModuleItem lesson;
    private CourseStructure structure;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        course = Course.builder().title("Нейрофитнес").build();
        course.setId(5L);

        Module module = new Module();
        module.setId(3L);
        module.setTitle("Модуль");
        module.setCourse(course);

        lesson = ModuleItem.builder().module(module).title("Урок").itemType(ModuleItem.ItemType.THEORY).orderIndex(1).build();
        lesson.setId(20L);

        enrollment = Enrollment.builder().user(student).course(course).accessEndDate(LocalDateTime.of(2027, 1, 1, 0, 0)).build();
        structure = new CourseStructure(course, List.of(new ModuleView(module, List.of(lesson), 2)));

        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(contentTranslationService.getCourseTitle(any(), any())).thenReturn("Нейрофитнес");
        when(progressService.getProgressPercent(enrollment, structure)).thenReturn(40);
        when(progressService.getLastOpenedItem(enrollment, structure)).thenReturn(lesson);
        when(practiceService.getStudentStats(any(), any())).thenReturn(StudentPracticeStatsView.builder().build());
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentWithoutCoursesSeesEmptyCabinet() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of());

        mockMvc.perform(get("/cabinet"))
                .andExpect(status().isOk())
                .andExpect(view().name("cabinet"))
                .andExpect(model().attribute("hasCourses", false))
                .andExpect(model().attributeDoesNotExist("course"));

        verifyNoInteractions(courseService, todayService);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentWithCourseSeesProgressAndLastLesson() throws Exception {
        List<TodayTaskView> tasks = List.of();
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));
        when(todayService.getTasks(student)).thenReturn(tasks);

        mockMvc.perform(get("/cabinet"))
                .andExpect(status().isOk())
                .andExpect(view().name("cabinet"))
                .andExpect(model().attribute("hasCourses", true))
                .andExpect(model().attribute("course", course))
                .andExpect(model().attribute("courseTitle", "Нейрофитнес"))
                .andExpect(model().attribute("percent", 40))
                .andExpect(model().attribute("lastItem", lesson))
                .andExpect(model().attribute("moduleNumber", 2))
                .andExpect(model().attribute("moduleCount", 1))
                .andExpect(model().attribute("todayTasks", tasks))
                .andExpect(model().attribute("unviewedFeedbackCount", 0L));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void notStartedCourseHasModuleNumberZero() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));
        when(progressService.getLastOpenedItem(enrollment, structure)).thenReturn(null);

        mockMvc.perform(get("/cabinet"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("moduleNumber", 0));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void unviewedFeedbackCountIsShown() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of());
        when(practiceService.countUnviewedFeedback(student)).thenReturn(3L);

        mockMvc.perform(get("/cabinet"))
                .andExpect(model().attribute("unviewedFeedbackCount", 3L));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void myCoursesShowsEveryActiveCourse() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));

        List<?> courses = (List<?>) mockMvc.perform(get("/cabinet/courses"))
                .andExpect(status().isOk())
                .andExpect(view().name("my-courses"))
                .andReturn().getModelAndView().getModel().get("courses");

        assertEquals(1, courses.size());
        MyCourseView view = (MyCourseView) courses.get(0);
        assertEquals("Нейрофитнес", view.getTitle());
        assertEquals(40, view.getPercent());
        assertEquals(lesson, view.getLastItem());
        assertEquals("01.01.2027", view.getAccessEndDateText());
    }

    @Test
    void guestCannotOpenMyCourses() throws Exception {
        mockMvc.perform(get("/cabinet/courses"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void cabinetShowsPracticeAndAnswerCounters() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));
        when(practiceService.getStudentStats(student, null)).thenReturn(StudentPracticeStatsView.builder()
                .revisionNeededCount(1)
                .submittedCount(2)
                .build());
        when(supportService.countAnswered(student)).thenReturn(3L);

        mockMvc.perform(get("/cabinet"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("revisionCount", 1L))
                .andExpect(model().attribute("reviewCount", 2L))
                .andExpect(model().attribute("answeredCount", 3L));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void myCoursesShowsCompletedModules() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));
        when(progressService.countCompletedModules(enrollment, structure)).thenReturn(1);

        List<?> courses = (List<?>) mockMvc.perform(get("/cabinet/courses"))
                .andReturn().getModelAndView().getModel().get("courses");

        MyCourseView view = (MyCourseView) courses.get(0);
        assertEquals(1, view.getCompletedModules());
        assertEquals(1, view.getModuleCount());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void doneTabHidesNotFinishedCourse() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));

        List<?> courses = (List<?>) mockMvc.perform(get("/cabinet/courses").param("tab", "done"))
                .andExpect(model().attribute("tab", "done"))
                .andReturn().getModelAndView().getModel().get("courses");

        assertEquals(0, courses.size());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void activeTabHidesFinishedCourse() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));
        when(progressService.getProgressPercent(enrollment, structure)).thenReturn(100);

        List<?> active = (List<?>) mockMvc.perform(get("/cabinet/courses").param("tab", "active"))
                .andReturn().getModelAndView().getModel().get("courses");
        List<?> done = (List<?>) mockMvc.perform(get("/cabinet/courses").param("tab", "done"))
                .andReturn().getModelAndView().getModel().get("courses");

        assertEquals(0, active.size());
        assertEquals(1, done.size());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void courseWithCertificateIsDoneEvenBelowHundredPercent() throws Exception {
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));
        when(progressService.getProgressPercent(enrollment, structure)).thenReturn(90);
        when(progressService.hasCertificate(enrollment)).thenReturn(true);

        List<?> active = (List<?>) mockMvc.perform(get("/cabinet/courses").param("tab", "active"))
                .andReturn().getModelAndView().getModel().get("courses");
        List<?> done = (List<?>) mockMvc.perform(get("/cabinet/courses").param("tab", "done"))
                .andReturn().getModelAndView().getModel().get("courses");

        assertEquals(0, active.size());
        assertEquals(1, done.size());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void moduleCountSkipsModulesWithoutMandatoryItems() throws Exception {
        Module optionalModule = new Module();
        optionalModule.setId(4L);
        optionalModule.setCourse(course);
        ModuleItem optional = ModuleItem.builder().module(optionalModule).title("Доп").itemType(ModuleItem.ItemType.THEORY)
                .orderIndex(1).isMandatory(false).build();
        optional.setId(21L);
        CourseStructure twoModules = new CourseStructure(course, List.of(
                structure.getModules().get(0),
                new ModuleView(optionalModule, List.of(optional), 3)));
        when(courseService.getStructure(5L)).thenReturn(twoModules);
        when(accessService.getActiveEnrollments(student)).thenReturn(List.of(enrollment));

        List<?> courses = (List<?>) mockMvc.perform(get("/cabinet/courses"))
                .andReturn().getModelAndView().getModel().get("courses");

        MyCourseView view = (MyCourseView) courses.get(0);
        assertEquals(1, view.getModuleCount());
    }
}
