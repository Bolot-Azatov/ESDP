package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.test.esdp.dto.QuizQuestionForm;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.service.QuizService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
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

@WebMvcTest(controllers = AdminQuizController.class)
class AdminQuizControllerTest extends ControllerTestBase {

    @MockitoBean
    private QuizService quizService;

    private ModuleItem item;

    @BeforeEach
    void setUp() {
        item = ModuleItem.builder().title("Контроль").itemType(ModuleItem.ItemType.CONTROL).build();
        item.setId(30L);
        when(quizService.getControlItem(30L)).thenReturn(item);
        when(quizService.getQuestions(30L)).thenReturn(List.of());
    }

    private MockHttpServletRequestBuilder question(String a, String b, String c, String d, String correct) {
        return post("/admin/items/30/questions").with(csrf())
                .param("text", "Сколько долей у мозга?")
                .param("options[0]", a)
                .param("options[1]", b)
                .param("options[2]", c)
                .param("options[3]", d)
                .param("correctIndex", correct);
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentGets403() throws Exception {
        mockMvc.perform(get("/admin/items/30/questions"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void questionsPageIsShown() throws Exception {
        mockMvc.perform(get("/admin/items/30/questions"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/quiz-questions"))
                .andExpect(model().attribute("item", item))
                .andExpect(model().attribute("questions", List.of()))
                .andExpect(model().attributeExists("questionForm"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void validQuestionIsAdded() throws Exception {
        mockMvc.perform(question("2", "4", "", "", "1"))
                .andExpect(redirectedUrl("/admin/items/30/questions"))
                .andExpect(flash().attributeExists("quizMessage"));

        ArgumentCaptor<QuizQuestionForm> captor = ArgumentCaptor.forClass(QuizQuestionForm.class);
        verify(quizService).addQuestion(eq(30L), captor.capture());
        assertEquals(1, captor.getValue().getCorrectIndex());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void oneOptionIsNotEnough() throws Exception {
        mockMvc.perform(question("4", "", "", "", "0"))
                .andExpect(view().name("admin/quiz-questions"))
                .andExpect(model().attributeHasFieldErrorCode("questionForm", "options", "admin.quiz.validation.options"));

        verify(quizService, never()).addQuestion(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void correctAnswerMustBeFilledOption() throws Exception {
        mockMvc.perform(question("2", "4", "", "", "3"))
                .andExpect(model().attributeHasFieldErrorCode("questionForm", "correctIndex", "admin.quiz.validation.correct"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void missingCorrectAnswerIsRejected() throws Exception {
        mockMvc.perform(post("/admin/items/30/questions").with(csrf())
                        .param("text", "Вопрос")
                        .param("options[0]", "А")
                        .param("options[1]", "Б")
                        .param("options[2]", "")
                        .param("options[3]", ""))
                .andExpect(model().attributeHasFieldErrorCode("questionForm", "correctIndex", "admin.quiz.validation.correct"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void tooLongOptionIsRejected() throws Exception {
        mockMvc.perform(question("а".repeat(501), "Б", "", "", "1"))
                .andExpect(model().attributeHasFieldErrorCode("questionForm", "options", "admin.quiz.validation.optionSize"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void wrongNumberOfOptionsIsRejected() throws Exception {
        mockMvc.perform(post("/admin/items/30/questions").with(csrf())
                        .param("text", "Вопрос")
                        .param("options", "А", "Б")
                        .param("correctIndex", "0"))
                .andExpect(view().name("admin/quiz-questions"))
                .andExpect(model().attributeHasFieldErrorCode("questionForm", "options", "admin.quiz.validation.options"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void emptyQuestionTextIsRejected() throws Exception {
        mockMvc.perform(post("/admin/items/30/questions").with(csrf())
                        .param("text", "")
                        .param("options[0]", "А")
                        .param("options[1]", "Б")
                        .param("options[2]", "")
                        .param("options[3]", "")
                        .param("correctIndex", "0"))
                .andExpect(model().attributeHasFieldErrors("questionForm", "text"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void questionIsDeleted() throws Exception {
        when(quizService.deleteQuestion(7L)).thenReturn(30L);

        mockMvc.perform(post("/admin/questions/7/delete").with(csrf()))
                .andExpect(redirectedUrl("/admin/items/30/questions"))
                .andExpect(flash().attributeExists("quizMessage"));
    }
}
