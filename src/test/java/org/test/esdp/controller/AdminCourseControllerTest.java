package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.service.AdminCourseService;
import org.test.esdp.service.AdminTranslationService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminCourseController.class)
class AdminCourseControllerTest extends ControllerTestBase {

    @MockitoBean
    private AdminCourseService adminCourseService;
    @MockitoBean
    private AdminTranslationService adminTranslationService;
    @MockitoBean
    private FileStorageService fileStorageService;
    @MockitoBean
    private MarkdownService markdownService;

    private final MockMultipartFile cover = new MockMultipartFile("coverFile", "cover.png", "image/png", new byte[]{1, 2});

    @BeforeEach
    void setUp() {
        when(adminCourseService.getCategories()).thenReturn(List.of());
        when(adminCourseService.getCurrencies()).thenReturn(List.of("KGS"));
        when(adminTranslationService.getCourseStatuses(5L)).thenReturn(Map.of());
    }

    private MockMultipartHttpServletRequestBuilder validCourse(String url) {
        MockMultipartHttpServletRequestBuilder request = multipart(url);
        request.param("categoryId", "1")
                .param("title", "Нейрофитнес")
                .param("price", "5000")
                .param("currency", "KGS")
                .param("accessDurationDays", "180")
                .with(csrf());
        return request;
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/courses"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void curatorGets403() throws Exception {
        mockMvc.perform(get("/admin/courses/new"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void coursesArePaged() throws Exception {
        Course course = Course.builder().title("Курс").build();
        Page<Course> page = new PageImpl<>(List.of(course));
        when(adminCourseService.getCourses(0, 20)).thenReturn(page);

        mockMvc.perform(get("/admin/courses"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/courses"))
                .andExpect(model().attribute("courses", List.of(course)))
                .andExpect(model().attribute("page", page));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void publishIsToggled() throws Exception {
        mockMvc.perform(post("/admin/courses/5/publish").with(csrf()))
                .andExpect(redirectedUrl("/admin/courses"))
                .andExpect(flash().attributeExists("courseMessage"));

        verify(adminCourseService).togglePublish(5L);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void newCourseFormHasCategoriesAndCurrencies() throws Exception {
        mockMvc.perform(get("/admin/courses/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/course-form"))
                .andExpect(model().attributeExists("courseForm", "categories"))
                .andExpect(model().attribute("currencies", List.of("KGS")))
                .andExpect(model().attributeDoesNotExist("courseId"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void editFormShowsTranslations() throws Exception {
        CourseForm form = new CourseForm();
        when(adminCourseService.toForm(5L)).thenReturn(form);

        mockMvc.perform(get("/admin/courses/5/edit"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("courseForm", form))
                .andExpect(model().attribute("courseId", 5L))
                .andExpect(model().attribute("languages", ContentLanguage.translations()))
                .andExpect(model().attribute("courseTranslationStatuses", Map.of()));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void courseWithCoverIsCreated() throws Exception {
        when(fileStorageService.save(any(), eq("covers"))).thenReturn("covers/c.png");

        mockMvc.perform(validCourse("/admin/courses").file(cover))
                .andExpect(redirectedUrl("/admin/courses"))
                .andExpect(flash().attributeExists("courseMessage"));

        ArgumentCaptor<CourseForm> captor = ArgumentCaptor.forClass(CourseForm.class);
        verify(adminCourseService).create(captor.capture());
        assertEquals("/uploads/covers/c.png", captor.getValue().getCoverUrl());
        assertEquals(180, captor.getValue().getAccessDurationDays());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidCourseReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/courses").with(csrf()).param("title", "<b>Курс</b>").param("accessDurationDays", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/course-form"))
                .andExpect(model().attributeHasFieldErrors("courseForm", "categoryId", "title", "price", "accessDurationDays"));

        verify(adminCourseService, never()).create(any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void badCoverIsShownOnCreateForm() throws Exception {
        when(fileStorageService.save(any(), eq("covers"))).thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный файл"));

        mockMvc.perform(validCourse("/admin/courses").file(cover))
                .andExpect(view().name("admin/course-form"))
                .andExpect(model().attributeHasErrors("courseForm"));

        verify(adminCourseService, never()).create(any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void updateKeepsOldCover() throws Exception {
        CourseForm saved = new CourseForm();
        saved.setCoverUrl("/uploads/covers/old.png");
        when(adminCourseService.toForm(5L)).thenReturn(saved);

        mockMvc.perform(validCourse("/admin/courses/5"))
                .andExpect(redirectedUrl("/admin/courses/5/edit"))
                .andExpect(flash().attributeExists("versionMessage"));

        ArgumentCaptor<CourseForm> captor = ArgumentCaptor.forClass(CourseForm.class);
        verify(adminCourseService).update(eq(5L), captor.capture());
        assertEquals("/uploads/covers/old.png", captor.getValue().getCoverUrl());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void updateWithNewCover() throws Exception {
        when(fileStorageService.save(any(), eq("covers"))).thenReturn("covers/new.png");

        mockMvc.perform(validCourse("/admin/courses/5").file(cover))
                .andExpect(redirectedUrl("/admin/courses/5/edit"));

        ArgumentCaptor<CourseForm> captor = ArgumentCaptor.forClass(CourseForm.class);
        verify(adminCourseService).update(eq(5L), captor.capture());
        assertEquals("/uploads/covers/new.png", captor.getValue().getCoverUrl());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void updateWithCoverUrlInForm() throws Exception {
        mockMvc.perform(validCourse("/admin/courses/5").param("coverUrl", "https://cdn.test/c.png"))
                .andExpect(redirectedUrl("/admin/courses/5/edit"));

        verify(adminCourseService, never()).toForm(anyLong());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidUpdateReturnsFormWithTranslations() throws Exception {
        mockMvc.perform(post("/admin/courses/5").with(csrf()).param("title", ""))
                .andExpect(view().name("admin/course-form"))
                .andExpect(model().attribute("courseId", 5L))
                .andExpect(model().attributeExists("courseTranslationStatuses"));

        verify(adminCourseService, never()).update(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void badCoverOnUpdateIsShownOnForm() throws Exception {
        when(fileStorageService.save(any(), eq("covers"))).thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный файл"));

        mockMvc.perform(validCourse("/admin/courses/5").file(cover))
                .andExpect(view().name("admin/course-form"))
                .andExpect(model().attribute("courseId", 5L));

        verify(adminCourseService, never()).update(anyLong(), any());
    }
}
