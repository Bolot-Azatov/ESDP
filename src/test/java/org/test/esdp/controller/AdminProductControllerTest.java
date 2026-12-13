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
import org.test.esdp.dto.ProductForm;
import org.test.esdp.model.Product;
import org.test.esdp.service.AdminCourseService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ProductService;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminProductController.class)
class AdminProductControllerTest extends ControllerTestBase {

    @MockitoBean
    private ProductService productService;
    @MockitoBean
    private AdminCourseService adminCourseService;
    @MockitoBean
    private FileStorageService fileStorageService;
    @MockitoBean
    private MarkdownService markdownService;

    private final MockMultipartFile pdf = new MockMultipartFile("pdfFile", "guide.pdf", "application/pdf", "%PDF-1.7".getBytes());

    private final MockMultipartFile cover = new MockMultipartFile("coverFile", "cover.png", "image/png", new byte[]{1, 2});

    @BeforeEach
    void setUp() {
        when(adminCourseService.getCurrencies()).thenReturn(List.of("KGS", "RUB", "USD"));
    }

    private MockMultipartHttpServletRequestBuilder validProduct(String url) {
        MockMultipartHttpServletRequestBuilder request = multipart(url);
        request.param("title", "Гайд по сну")
                .param("productType", "GUIDE")
                .param("price", "990")
                .param("currency", "KGS")
                .with(csrf());
        return request;
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentGets403() throws Exception {
        mockMvc.perform(get("/admin/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void productsArePaged() throws Exception {
        Page<Product> page = new PageImpl<>(List.of());
        when(productService.getProducts(0, 20)).thenReturn(page);

        mockMvc.perform(get("/admin/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/products"))
                .andExpect(model().attribute("page", page));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void publishIsToggled() throws Exception {
        mockMvc.perform(post("/admin/products/2/publish").with(csrf()))
                .andExpect(redirectedUrl("/admin/products"))
                .andExpect(flash().attributeExists("productMessage"));

        verify(productService).togglePublish(2L);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void newFormHasTypesAndCurrencies() throws Exception {
        mockMvc.perform(get("/admin/products/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeExists("productForm"))
                .andExpect(model().attribute("productTypes", Product.ProductType.values()))
                .andExpect(model().attribute("currencies", List.of("KGS", "RUB", "USD")));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void editFormIsFilled() throws Exception {
        ProductForm form = new ProductForm();
        when(productService.toForm(2L)).thenReturn(form);

        mockMvc.perform(get("/admin/products/2/edit"))
                .andExpect(model().attribute("productForm", form))
                .andExpect(model().attribute("productId", 2L));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void productWithCoverIsCreated() throws Exception {
        when(fileStorageService.save(any(), eq("covers"))).thenReturn("covers/abc.png");

        mockMvc.perform(validProduct("/admin/products").file(cover))
                .andExpect(redirectedUrl("/admin/products"))
                .andExpect(flash().attributeExists("productMessage"));

        ArgumentCaptor<ProductForm> captor = ArgumentCaptor.forClass(ProductForm.class);
        verify(productService).create(captor.capture());
        assertEquals("/uploads/covers/abc.png", captor.getValue().getCoverUrl());
        assertEquals(Product.ProductType.GUIDE, captor.getValue().getProductType());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void productWithoutCoverIsCreated() throws Exception {
        mockMvc.perform(validProduct("/admin/products"))
                .andExpect(redirectedUrl("/admin/products"));

        verify(fileStorageService, never()).save(any(), any());
        verify(productService).create(any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidProductReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/products").with(csrf()).param("title", "").param("price", "-1").param("currency", "EUR"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasFieldErrors("productForm", "title", "productType", "price", "currency"))
                .andExpect(model().attributeExists("currencies"));

        verify(productService, never()).create(any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void badCoverFileIsShownOnForm() throws Exception {
        when(fileStorageService.save(any(), eq("covers")))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный файл"));

        mockMvc.perform(validProduct("/admin/products").file(cover))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasErrors("productForm"));

        verify(productService, never()).create(any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void updateKeepsOldCoverWhenNoFile() throws Exception {
        ProductForm saved = new ProductForm();
        saved.setCoverUrl("/uploads/covers/old.png");
        when(productService.toForm(2L)).thenReturn(saved);

        mockMvc.perform(validProduct("/admin/products/2"))
                .andExpect(redirectedUrl("/admin/products/2/edit"));

        ArgumentCaptor<ProductForm> captor = ArgumentCaptor.forClass(ProductForm.class);
        verify(productService).update(eq(2L), captor.capture());
        assertEquals("/uploads/covers/old.png", captor.getValue().getCoverUrl());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void updateWithNewCover() throws Exception {
        when(fileStorageService.save(any(), eq("covers"))).thenReturn("covers/new.png");

        mockMvc.perform(validProduct("/admin/products/2").file(cover))
                .andExpect(redirectedUrl("/admin/products/2/edit"));

        ArgumentCaptor<ProductForm> captor = ArgumentCaptor.forClass(ProductForm.class);
        verify(productService).update(eq(2L), captor.capture());
        assertEquals("/uploads/covers/new.png", captor.getValue().getCoverUrl());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void updateKeepsCoverUrlFromForm() throws Exception {
        mockMvc.perform(validProduct("/admin/products/2").param("coverUrl", "https://cdn.test/c.png"))
                .andExpect(redirectedUrl("/admin/products/2/edit"));

        verify(productService, never()).toForm(anyLong());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidUpdateReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/products/2").with(csrf()).param("title", ""))
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attribute("productId", 2L));

        verify(productService, never()).update(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void badCoverOnUpdateIsShownOnForm() throws Exception {
        when(fileStorageService.save(any(), eq("covers")))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный файл"));

        mockMvc.perform(validProduct("/admin/products/2").file(cover))
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attribute("productId", 2L));

        verify(productService, never()).update(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void productWithPdfIsCreated() throws Exception {
        when(fileStorageService.save(any(), eq("products"))).thenReturn("products/guide.pdf");

        mockMvc.perform(validProduct("/admin/products").file(pdf))
                .andExpect(redirectedUrl("/admin/products"))
                .andExpect(flash().attributeExists("productMessage"));

        ArgumentCaptor<ProductForm> captor = ArgumentCaptor.forClass(ProductForm.class);
        verify(productService).create(captor.capture());
        assertEquals("products/guide.pdf", captor.getValue().getFileUrl());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void badPdfFileIsShownOnForm() throws Exception {
        when(fileStorageService.save(any(), eq("products")))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Только PDF"));

        mockMvc.perform(validProduct("/admin/products").file(pdf))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasErrors("productForm"));

        verify(productService, never()).create(any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void updateWithNewPdfSetsFileUrl() throws Exception {
        when(fileStorageService.save(any(), eq("products"))).thenReturn("products/new.pdf");

        mockMvc.perform(validProduct("/admin/products/2").file(pdf).param("coverUrl", "https://cdn.test/c.png"))
                .andExpect(redirectedUrl("/admin/products/2/edit"));

        ArgumentCaptor<ProductForm> captor = ArgumentCaptor.forClass(ProductForm.class);
        verify(productService).update(eq(2L), captor.capture());
        assertEquals("products/new.pdf", captor.getValue().getFileUrl());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void replacingPdfDeletesOldFile() throws Exception {
        ProductForm saved = new ProductForm();
        saved.setFileUrl("products/old.pdf");
        when(productService.toForm(2L)).thenReturn(saved);
        when(fileStorageService.save(any(), eq("products"))).thenReturn("products/new.pdf");

        mockMvc.perform(validProduct("/admin/products/2").file(pdf).param("coverUrl", "https://cdn.test/c.png"))
                .andExpect(redirectedUrl("/admin/products/2/edit"));

        verify(fileStorageService).delete("products/old.pdf");
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void failedPdfUploadDeletesNewCover() throws Exception {
        when(fileStorageService.save(any(), eq("covers"))).thenReturn("covers/new.png");
        when(fileStorageService.save(any(), eq("products")))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "bad pdf"));

        mockMvc.perform(validProduct("/admin/products").file(cover).file(pdf))
                .andExpect(view().name("admin/product-form"));

        verify(fileStorageService).delete("/uploads/covers/new.png");
        verify(productService, never()).create(any());
    }
}
