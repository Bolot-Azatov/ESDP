package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.model.Product;
import org.test.esdp.model.User;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.ProductService;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CabinetProductController.class)
@Import(LocalFileStorageTestConfig.class)
@TestPropertySource(properties = "app.upload-dir=target/test-uploads")
class CabinetProductControllerTest extends ControllerTestBase {

    @MockitoBean
    private OrderService orderService;
    @MockitoBean
    private ProductService productService;

    private User student;
    private Product product;

    @BeforeEach
    void setUp() throws Exception {
        Path dir = Path.of("target/test-uploads/products");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("guide.pdf"), "%PDF-1.7 методичка", StandardCharsets.UTF_8);

        student = user(1L, STUDENT);
        product = Product.builder().title("Методичка по сну").productType(Product.ProductType.GUIDE)
                .price(new BigDecimal("900")).fileUrl("products/guide.pdf").build();
        product.setId(7L);

        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(productService.getById(7L)).thenReturn(product);
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet/products/7/download"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void ownerDownloadsPdf() throws Exception {
        when(orderService.hasPaidProduct(student, 7L)).thenReturn(true);

        mockMvc.perform(get("/cabinet/products/7/download"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Cache-Control", "no-store, private"))
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(content().string(containsString("%PDF-1.7")));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void notOwnerGetsForbidden() throws Exception {
        when(orderService.hasPaidProduct(student, 7L)).thenReturn(false);

        mockMvc.perform(get("/cabinet/products/7/download"))
                .andExpect(status().isForbidden());

        verify(productService, never()).getById(anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void productWithoutFileIsNotFound() throws Exception {
        product.setFileUrl(null);
        when(orderService.hasPaidProduct(student, 7L)).thenReturn(true);

        mockMvc.perform(get("/cabinet/products/7/download"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void pathOutsideProductsFolderIsNotFound() throws Exception {
        product.setFileUrl("materials/../../pom.xml");
        when(orderService.hasPaidProduct(student, 7L)).thenReturn(true);

        mockMvc.perform(get("/cabinet/products/7/download"))
                .andExpect(status().isNotFound());
    }
}
