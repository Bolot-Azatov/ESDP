package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.NeuroRitualLog;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface NeuroRitualLogRepository extends JpaRepository<NeuroRitualLog, Long> {

    Optional<NeuroRitualLog> findByUserIdAndRitualIdAndLogDate(Long userId, Long ritualId, LocalDate logDate);

    List<NeuroRitualLog> findByUserIdAndLogDateBetween(Long userId, LocalDate from, LocalDate to);
}