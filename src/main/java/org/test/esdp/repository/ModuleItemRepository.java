package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.ModuleItem;

public interface ModuleItemRepository extends JpaRepository<ModuleItem, Long> {
}
