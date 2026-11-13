package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.ItemCompletion;

import java.util.List;
import java.util.Optional;

public interface ItemCompletionRepository extends JpaRepository<ItemCompletion, Long> {

    Optional<ItemCompletion> findByEnrollmentIdAndModuleItemId(
            Long enrollmentId,
            Long moduleItemId
    );

    List<ItemCompletion> findByEnrollmentIdAndIsCompletedTrue(
            Long enrollmentId
    );

    @Query("""
            select count(c)
            from ItemCompletion c
            where c.enrollment.id = :enrollmentId
            and c.isCompleted = true
            and c.moduleItem.isMandatory = true
            and c.moduleItem.isActive = true
            and c.moduleItem.module.isActive = true
            and c.moduleItem.module.course.id = c.enrollment.course.id
            """)
    long countCompletedMandatory(
            @Param("enrollmentId") Long enrollmentId
    );
}