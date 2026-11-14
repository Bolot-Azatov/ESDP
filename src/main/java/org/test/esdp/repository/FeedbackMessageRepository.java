package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.FeedbackMessage;

import java.time.LocalDateTime;

public interface FeedbackMessageRepository extends JpaRepository<FeedbackMessage, Long> {

    long countByCreatedAtBetween(LocalDateTime from, LocalDateTime to);
}