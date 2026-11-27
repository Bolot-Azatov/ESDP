package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.NeuroTrainingLog;

import java.util.Optional;

public interface NeuroTrainingLogRepository extends JpaRepository<NeuroTrainingLog, Long> {

    Page<NeuroTrainingLog> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<NeuroTrainingLog> findFirstByUserIdAndModuleItemIdOrderByReactionTimeMsAsc(Long userId, Long itemId);

    Optional<NeuroTrainingLog> findFirstByUserIdAndModuleItemIdOrderByCreatedAtDesc(Long userId, Long itemId);

    Optional<NeuroTrainingLog> findFirstByUserIdOrderByReactionTimeMsAsc(Long userId);

    Optional<NeuroTrainingLog> findFirstByUserIdOrderByCreatedAtDesc(Long userId);

    Page<NeuroTrainingLog> findByUserIdAndModuleItemIdOrderByCreatedAtDesc(
            Long userId, Long moduleItemId, Pageable pageable);
}