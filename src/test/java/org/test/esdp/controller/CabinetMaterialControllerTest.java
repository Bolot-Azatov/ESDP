package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.StudentMaterialView;
import org.test.esdp.model.Product;
import org.test.esdp.model.User;
import org.test.esdp.service.MaterialService;
import org.test.esdp.service.OrderService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = CabinetMaterialController.class)
class CabinetMaterialControllerTest extends ControllerTestBase {

    @MockitoBean
    private MaterialService materialService;
    @MockitoBean
    private OrderService orderService;

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet/materials"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void materialsOfStudentAreShown() throws Exception {
        User student = user(1L, STUDENT);
        List<StudentMaterialView> materials = List.of(
                new StudentMaterialView(20L, "Конспект", "Курс", "Модуль", "notes.pdf", "/materials/20"));
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(materialService.getMaterialsForUser(student)).thenReturn(materials);
        List<Product> products = List.of(Product.builder().title("Методичка").build());
        when(orderService.getPaidProducts(student)).thenReturn(products);

        mockMvc.perform(get("/cabinet/materials"))
                .andExpect(status().isOk())
                .andExpect(view().name("cabinet/materials"))
                .andExpect(model().attribute("materials", materials))
                .andExpect(model().attribute("products", products));
    }
}
