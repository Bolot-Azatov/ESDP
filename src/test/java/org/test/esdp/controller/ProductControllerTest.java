package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Product;
import org.test.esdp.model.User;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
    @MockitoBean
    private OrderService orderService;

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

    @Test
    void guestSeesProductPageWithLoginButton() throws Exception {
        Product product = product();
        when(productService.getPublished(7L)).thenReturn(product);
        when(markdownService.toHtml("Описание")).thenReturn("<p>Описание</p>");

        mockMvc.perform(get("/products/7"))
                .andExpect(status().isOk())
                .andExpect(view().name("product"))
                .andExpect(model().attribute("product", product))
                .andExpect(model().attribute("descriptionHtml", "<p>Описание</p>"))
                .andExpect(model().attribute("owned", false))
                .andExpect(model().attribute("hasFile", true));

        verify(orderService, never()).hasPaidProduct(any(), anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void ownerSeesThatProductIsBought() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(productService.getPublished(7L)).thenReturn(product());
        when(orderService.hasPaidProduct(student, 7L)).thenReturn(true);

        mockMvc.perform(get("/products/7"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("owned", true));
    }

    @Test
    void unpublishedProductIsNotFound() throws Exception {
        when(productService.getPublished(8L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/products/8"))
                .andExpect(status().isNotFound());
    }

    private Product product() {
        Product product = Product.builder().title("Методичка").productType(Product.ProductType.GUIDE)
                .description("Описание").price(new BigDecimal("900")).fileUrl("products/guide.pdf").build();
        product.setId(7L);
        return product;
    }
}
