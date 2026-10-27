package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.SupportThread;

import java.util.List;

public interface SupportThreadRepository extends JpaRepository<SupportThread, Long> {

    List<SupportThread> findByStudentIdOrderByUpdatedAtDesc(Long studentId);

    List<SupportThread> findByCuratorIdOrderByUpdatedAtDesc(Long curatorId);

    List<SupportThread> findAllByOrderByUpdatedAtDesc();

    long countByCuratorIdAndStatus(Long curatorId, SupportThread.ThreadStatus status);
}
