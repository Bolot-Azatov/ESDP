package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.Enrollment;

import java.util.List;

public interface CuratorEnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByAssignedCuratorIdOrderByUpdatedAtDesc(Long curatorId);

    List<Enrollment> findAllByOrderByUpdatedAtDesc();

    Page<Enrollment> findByAssignedCuratorId(Long curatorId, Pageable pageable);

    @Query("select count(distinct e.user.id) from Enrollment e")
    long countDistinctStudents();

    @Query("select count(distinct e.user.id) from Enrollment e where e.assignedCurator.id = :curatorId")
    long countDistinctStudentsByCuratorId(@Param("curatorId") Long curatorId);
}