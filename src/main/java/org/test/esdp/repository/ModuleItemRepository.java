package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.ModuleItem;

import java.util.List;

public interface ModuleItemRepository extends JpaRepository<ModuleItem, Long> {
    List<ModuleItem> findByModuleIdOrderByOrderIndexAscIdAsc(Long moduleId);
}