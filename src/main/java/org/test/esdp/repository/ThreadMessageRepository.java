package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.ThreadMessage;

public interface ThreadMessageRepository extends JpaRepository<ThreadMessage, Long> {
}
