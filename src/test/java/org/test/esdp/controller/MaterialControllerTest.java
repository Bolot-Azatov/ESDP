package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.exception.CourseAccessDeniedException;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MaterialController.class)
@Import(LocalFileStorageTestConfig.class)
@TestPropertySource(properties = "app.upload-dir=target/test-uploads")
class MaterialControllerTest extends ControllerTestBase {

    @MockitoBean
    private AccessService accessService;
    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private ContentTranslationService contentTranslationService;

    private User student;
    private ModuleItem item;

    @BeforeEach
    void setUp() throws Exception {
        Path dir = Path.of("target/test-uploads/materials");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("notes.txt"), "Конспект урока", StandardCharsets.UTF_8);

        student = user(1L, STUDENT);
        Course course = Course.builder().title("Курс").build();
        course.setId(5L);
        Module module = new Module();
        module.setCourse(course);
        item = ModuleItem.builder().module(module).title("Конспект: урок 1").attachmentUrl("materials/notes.txt")
                .itemType(ModuleItem.ItemType.MATERIAL_PDF).orderIndex(1).build();
        item.setId(20L);

        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(courseService.getItem(20L)).thenReturn(item);
        when(courseService.getVisibleItem(5L, 20L)).thenReturn(item);
        when(courseService.getStructure(5L)).thenReturn(new CourseStructure(course, List.of()));
        when(contentTranslationService.getTexts(any(), any())).thenReturn(new CourseTexts(ContentLanguage.RU, "Курс"));
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/materials/20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentWithAccessDownloadsFile() throws Exception {
        mockMvc.perform(get("/materials/20"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(header().string("Content-Disposition", containsString(".txt")))
                .andExpect(header().string("Cache-Control", "no-store, private"))
                .andExpect(content().bytes("Конспект урока".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentWithoutAccessGets403() throws Exception {
        doThrow(new CourseAccessDeniedException(5L)).when(accessService).checkAccess(student, 5L);

        mockMvc.perform(get("/materials/20"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void itemWithoutFileGets404() throws Exception {
        item.setAttachmentUrl(null);

        mockMvc.perform(get("/materials/20"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void missingFileOnDiskGets404() throws Exception {
        item.setAttachmentUrl("materials/absent.pdf");

        mockMvc.perform(get("/materials/20"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void pathOutsideUploadFolderGets404() throws Exception {
        item.setAttachmentUrl("../../pom.xml");

        mockMvc.perform(get("/materials/20"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void fileWithoutTitleKeepsDiskName() throws Exception {
        item.setTitle(" ");

        mockMvc.perform(get("/materials/20"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("notes.txt")));
    }
}
