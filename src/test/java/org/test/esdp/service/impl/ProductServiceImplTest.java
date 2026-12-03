package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.ProductForm;
import org.test.esdp.model.Product;
import org.test.esdp.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductServiceImpl service;

    private Page<Product> page(int number, long total) {
        return new PageImpl<>(List.of(new Product()), PageRequest.of(number, 12), total);
    }

    private ProductForm form() {
        ProductForm form = new ProductForm();
        form.setTitle("  Гайд  ");
        form.setProductType(Product.ProductType.GUIDE);
        form.setDescription("  ");
        form.setCoverUrl(" /uploads/covers/a.png ");
        form.setPrice(new BigDecimal("1500"));
        form.setCurrency("KGS");
        form.setIsPublished(null);
        form.setSortOrder(null);
        return form;
    }

    @Test
    void firstPageReturnedWithoutSecondQuery() {
        Page<Product> first = page(0, 30);
        when(productRepository.findByIsPublishedTrueOrderBySortOrderAsc(PageRequest.of(0, 12))).thenReturn(first);

        assertSame(first, service.findPublishedPage(0));
        assertSame(first, service.findPublishedPage(-3));
        verify(productRepository, times(2)).findByIsPublishedTrueOrderBySortOrderAsc(any(Pageable.class));
    }

    @Test
    void typeFilterUsesTypeQuery() {
        Page<Product> first = page(0, 3);
        when(productRepository.findByIsPublishedTrueAndProductTypeOrderBySortOrderAsc(Product.ProductType.GUIDE, PageRequest.of(0, 12))).thenReturn(first);

        assertSame(first, service.findPublishedPage(Product.ProductType.GUIDE, 5));
        verify(productRepository, never()).findByIsPublishedTrueOrderBySortOrderAsc(any(Pageable.class));
    }

    @Test
    void typeFilterGoesToLastPage() {
        Page<Product> last = page(1, 20);
        when(productRepository.findByIsPublishedTrueAndProductTypeOrderBySortOrderAsc(Product.ProductType.WORKSHOP, PageRequest.of(0, 12))).thenReturn(page(0, 20));
        when(productRepository.findByIsPublishedTrueAndProductTypeOrderBySortOrderAsc(Product.ProductType.WORKSHOP, PageRequest.of(1, 12))).thenReturn(last);

        assertSame(last, service.findPublishedPage(Product.ProductType.WORKSHOP, 9));
    }

    @Test
    void noTypeShowsAllProducts() {
        Page<Product> first = page(0, 3);
        when(productRepository.findByIsPublishedTrueOrderBySortOrderAsc(PageRequest.of(0, 12))).thenReturn(first);

        assertSame(first, service.findPublishedPage(null, 0));
    }

    @Test
    void tooBigPageGoesToLastPage() {
        Page<Product> last = page(2, 30);
        when(productRepository.findByIsPublishedTrueOrderBySortOrderAsc(PageRequest.of(0, 12))).thenReturn(page(0, 30));
        when(productRepository.findByIsPublishedTrueOrderBySortOrderAsc(PageRequest.of(2, 12))).thenReturn(last);

        assertSame(last, service.findPublishedPage(99));
    }

    @Test
    void adminListGoesToLastPageWhenTooFar() {
        Page<Product> first = new PageImpl<>(Collections.emptyList(), PageRequest.of(5, 10), 25);
        Page<Product> last = new PageImpl<>(List.of(new Product()), PageRequest.of(2, 10), 25);
        when(productRepository.findAll(any(Pageable.class))).thenReturn(first, last);

        assertSame(last, service.getProducts(5, 10));
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productRepository, times(2)).findAll(captor.capture());
        assertEquals(5, captor.getAllValues().get(0).getPageNumber());
        assertEquals(2, captor.getAllValues().get(1).getPageNumber());
    }

    @Test
    void adminListEmptyStaysOnFirstPage() {
        Page<Product> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(productRepository.findAll(any(Pageable.class))).thenReturn(empty);

        assertSame(empty, service.getProducts(-1, 10));
        verify(productRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void toFormCopiesFields() {
        Product product = Product.builder().title("Гайд").productType(Product.ProductType.WORKSHOP)
                .description("Описание").coverUrl("/c.png").price(BigDecimal.TEN).currency("USD")
                .isPublished(true).sortOrder(3).fileUrl("products/guide.pdf").build();
        when(productRepository.findById(4L)).thenReturn(Optional.of(product));

        ProductForm form = service.toForm(4L);

        assertEquals("Гайд", form.getTitle());
        assertEquals(Product.ProductType.WORKSHOP, form.getProductType());
        assertEquals("Описание", form.getDescription());
        assertEquals("/c.png", form.getCoverUrl());
        assertEquals(BigDecimal.TEN, form.getPrice());
        assertEquals("USD", form.getCurrency());
        assertTrue(form.getIsPublished());
        assertEquals(3, form.getSortOrder());
        assertEquals("products/guide.pdf", form.getFileUrl());
    }

    @Test
    void updateKeepsExistingFileUrlWhenBlank() {
        Product product = Product.builder().title("Старый").fileUrl("products/old.pdf").build();
        when(productRepository.findById(4L)).thenReturn(Optional.of(product));
        ProductForm form = form();
        form.setFileUrl(null);

        service.update(4L, form);

        assertEquals("products/old.pdf", product.getFileUrl());
    }

    @Test
    void unknownProductGives404() {
        when(productRepository.findById(9L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.toForm(9L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void createTrimsAndFillsDefaults() {
        Product product = service.create(form());

        verify(productRepository).save(product);
        assertEquals("Гайд", product.getTitle());
        assertNull(product.getDescription());
        assertEquals("/uploads/covers/a.png", product.getCoverUrl());
        assertEquals(new BigDecimal("1500"), product.getPrice());
        assertFalse(product.getIsPublished());
        assertEquals(0, product.getSortOrder());
    }

    @Test
    void updateChangesExistingProduct() {
        Product product = Product.builder().title("Старый").build();
        when(productRepository.findById(4L)).thenReturn(Optional.of(product));
        ProductForm form = form();
        form.setIsPublished(true);
        form.setSortOrder(7);

        service.update(4L, form);

        verify(productRepository).save(product);
        assertEquals("Гайд", product.getTitle());
        assertTrue(product.getIsPublished());
        assertEquals(7, product.getSortOrder());
    }

    @Test
    void updateUnknownProductDoesNotSave() {
        when(productRepository.findById(9L)).thenReturn(Optional.empty());
        ProductForm form = form();

        assertThrows(ResponseStatusException.class, () -> service.update(9L, form));
        verify(productRepository, never()).save(any());
    }

    @Test
    void togglePublishSwitchesState() {
        Product product = Product.builder().title("Гайд").isPublished(false).build();
        when(productRepository.findById(4L)).thenReturn(Optional.of(product));

        service.togglePublish(4L);
        assertTrue(product.getIsPublished());

        service.togglePublish(4L);
        assertFalse(product.getIsPublished());
        verify(productRepository, times(2)).save(product);
    }
}
