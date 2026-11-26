package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderBySortOrderAsc();

    boolean existsByCode(String code);
}