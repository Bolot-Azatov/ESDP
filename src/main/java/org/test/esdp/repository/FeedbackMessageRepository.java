package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.FeedbackMessage;

public interface FeedbackMessageRepository extends JpaRepository<FeedbackMessage, Long> {
}