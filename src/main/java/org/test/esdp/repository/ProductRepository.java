package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.Product;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByIsPublishedTrueOrderBySortOrderAsc(Pageable pageable);

    Page<Product> findByIsPublishedTrueAndProductTypeOrderBySortOrderAsc(Product.ProductType productType, Pageable pageable);

    Optional<Product> findByIdAndIsPublishedTrue(Long id);
}
