package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.ProductForm;
import org.test.esdp.model.Product;

public interface ProductService {

    Page<Product> findPublishedPage(int requestedPage);

    Page<Product> findPublishedPage(Product.ProductType type, int requestedPage);

    Page<Product> getProducts(int page, int size);

    ProductForm toForm(Long productId);

    Product create(ProductForm form);

    void update(Long productId, ProductForm form);

    void togglePublish(Long productId);

    Product getPublished(Long productId);

    Product getById(Long productId);
}
