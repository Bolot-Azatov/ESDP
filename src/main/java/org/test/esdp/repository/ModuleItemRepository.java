package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.ModuleItem;

import java.util.List;

public interface ModuleItemRepository extends JpaRepository<ModuleItem, Long> {

    List<ModuleItem> findByModuleIdOrderByOrderIndexAscIdAsc(Long moduleId);

    @Query("""
            select count(item)
            from ModuleItem item
            where item.module.course.id = :courseId
            and item.isMandatory = true
            and item.isActive = true
            and item.module.isActive = true
            """)
    long countActiveMandatoryByCourseId(
            @Param("courseId") Long courseId
    );
}