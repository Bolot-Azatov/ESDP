package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroTrainingLog;
import org.test.esdp.model.User;
import org.test.esdp.service.TrainingService;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = CabinetTrainingController.class)
class CabinetTrainingControllerTest extends ControllerTestBase {

    @MockitoBean
    private TrainingService trainingService;

    private User student;
    private Page<NeuroTrainingLog> history;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        history = new PageImpl<>(List.of());
        when(userService.getByEmail(STUDENT)).thenReturn(student);
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet/trainings"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void historyBestResultAndTrainingAreShown() throws Exception {
        NeuroTrainingLog best = NeuroTrainingLog.builder().build();
        ModuleItem item = ModuleItem.builder().title("Тренировка").build();
        when(trainingService.getHistory(student, 2, 20)).thenReturn(history);
        when(trainingService.getBestOverall(student)).thenReturn(Optional.of(best));
        when(trainingService.findFirstTrainingItem(student)).thenReturn(Optional.of(item));

        mockMvc.perform(get("/cabinet/trainings").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("cabinet/trainings"))
                .andExpect(model().attribute("historyPage", history))
                .andExpect(model().attribute("best", best))
                .andExpect(model().attribute("trainingItem", item));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void withoutTrainingsBestAndItemAreMissing() throws Exception {
        when(trainingService.getHistory(student, 0, 20)).thenReturn(history);
        when(trainingService.getBestOverall(student)).thenReturn(Optional.empty());
        when(trainingService.findFirstTrainingItem(student)).thenReturn(Optional.empty());

        mockMvc.perform(get("/cabinet/trainings"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("best", "trainingItem"));

        verify(trainingService).getHistory(student, 0, 20);
    }
}
