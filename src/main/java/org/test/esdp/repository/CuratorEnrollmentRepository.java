package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.Enrollment;

import java.util.List;

public interface CuratorEnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByAssignedCuratorIdOrderByUpdatedAtDesc(Long curatorId);

    List<Enrollment> findAllByOrderByUpdatedAtDesc();
}