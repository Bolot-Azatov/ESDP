package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.ProductForm;
import org.test.esdp.model.Product;
import org.test.esdp.repository.ProductRepository;
import org.test.esdp.service.ProductService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private static final int PAGE_SIZE = 12;

    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<Product> findPublishedPage(int requestedPage) {
        Page<Product> firstPage = productRepository.findByIsPublishedTrueOrderBySortOrderAsc(PageRequest.of(0, PAGE_SIZE));

        int lastPage = Math.max(0, firstPage.getTotalPages() - 1);
        int safePage = Math.max(0, Math.min(requestedPage, lastPage));

        if (safePage == 0) {
            return firstPage;
        }

        return productRepository.findByIsPublishedTrueOrderBySortOrderAsc(PageRequest.of(safePage, PAGE_SIZE));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> findPublishedPage(Product.ProductType type, int requestedPage) {
        if (type == null) {
            return findPublishedPage(requestedPage);
        }

        Page<Product> firstPage = productRepository.findByIsPublishedTrueAndProductTypeOrderBySortOrderAsc(type, PageRequest.of(0, PAGE_SIZE));

        int lastPage = Math.max(0, firstPage.getTotalPages() - 1);
        int safePage = Math.max(0, Math.min(requestedPage, lastPage));

        if (safePage == 0) {
            return firstPage;
        }

        return productRepository.findByIsPublishedTrueAndProductTypeOrderBySortOrderAsc(type, PageRequest.of(safePage, PAGE_SIZE));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> getProducts(int page, int size) {
        Sort sort = Sort.by("sortOrder").ascending().and(Sort.by("id").ascending());
        Page<Product> products = productRepository.findAll(PageRequest.of(Math.max(page, 0), size, sort));

        if (products.getTotalPages() > 0 && page >= products.getTotalPages()) {
            products = productRepository.findAll(PageRequest.of(products.getTotalPages() - 1, size, sort));
        }

        return products;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductForm toForm(Long productId) {
        Product product = findProduct(productId);

        ProductForm form = new ProductForm();
        form.setTitle(product.getTitle());
        form.setProductType(product.getProductType());
        form.setDescription(product.getDescription());
        form.setCoverUrl(product.getCoverUrl());
        form.setFileUrl(product.getFileUrl());
        form.setPrice(product.getPrice());
        form.setCurrency(product.getCurrency());
        form.setIsPublished(product.getIsPublished());
        form.setSortOrder(product.getSortOrder());
        return form;
    }

    @Override
    @Transactional
    public Product create(ProductForm form) {
        Product product = new Product();
        fillProduct(product, form, false);
        productRepository.save(product);
        log.info("Создан продукт id={} «{}»", product.getId(), product.getTitle());
        return product;
    }

    @Override
    @Transactional
    public void update(Long productId, ProductForm form) {
        Product product = findProduct(productId);
        fillProduct(product, form, true);
        productRepository.save(product);
        log.info("Изменён продукт id={} «{}»", product.getId(), product.getTitle());
    }

    @Override
    @Transactional
    public void togglePublish(Long productId) {
        Product product = findProduct(productId);
        boolean published = Boolean.TRUE.equals(product.getIsPublished());
        product.setIsPublished(!published);
        productRepository.save(product);
        log.info("Продукт id={} теперь {}", productId, published ? "черновик" : "опубликован");
    }

    private void fillProduct(Product product, ProductForm form, boolean keepExistingFileWhenBlank) {
        product.setTitle(form.getTitle().trim());
        product.setProductType(form.getProductType());
        product.setDescription(emptyToNull(form.getDescription()));
        product.setCoverUrl(emptyToNull(form.getCoverUrl()));
        String fileUrl = emptyToNull(form.getFileUrl());
        if (fileUrl != null || !keepExistingFileWhenBlank) {
            product.setFileUrl(fileUrl);
        }
        product.setPrice(form.getPrice());
        product.setCurrency(form.getCurrency());
        product.setIsPublished(Boolean.TRUE.equals(form.getIsPublished()));
        product.setSortOrder(form.getSortOrder() == null ? 0 : form.getSortOrder());
    }

    @Override
    @Transactional(readOnly = true)
    public Product getPublished(Long productId) {
        Optional<Product> product = productRepository.findByIdAndIsPublishedTrue(productId);
        if (product.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Продукт не найден");
        }
        return product.get();
    }

    @Override
    @Transactional(readOnly = true)
    public Product getById(Long productId) {
        return findProduct(productId);
    }

    private Product findProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Продукт не найден"));
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
