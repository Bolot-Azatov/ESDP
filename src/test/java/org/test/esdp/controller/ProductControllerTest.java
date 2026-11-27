package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.model.Product;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ProductService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = ProductController.class)
class ProductControllerTest extends ControllerTestBase {

    @MockitoBean
    private ProductService productService;
    @MockitoBean
    private MarkdownService markdownService;

    @Test
    void guestSeesPublishedProducts() throws Exception {
        Page<Product> page = new PageImpl<>(List.of());
        when(productService.findPublishedPage(null, 0)).thenReturn(page);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("products"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attributeDoesNotExist("type"));
    }

    @Test
    void typeTabFiltersProducts() throws Exception {
        Page<Product> page = new PageImpl<>(List.of());
        when(productService.findPublishedPage(Product.ProductType.INTENSIVE, 1)).thenReturn(page);

        mockMvc.perform(get("/products").param("type", "INTENSIVE").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("type", "INTENSIVE"));
    }

    @Test
    void unknownTypeShowsAllProducts() throws Exception {
        Page<Product> page = new PageImpl<>(List.of());
        when(productService.findPublishedPage(null, 0)).thenReturn(page);

        mockMvc.perform(get("/products").param("type", "SECRET"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attributeDoesNotExist("type"));
    }
}
