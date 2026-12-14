package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.NeuroRitual;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NeuroRitualRepository extends JpaRepository<NeuroRitual, Long> {

    Optional<NeuroRitual> findByModuleItemId(Long itemId);

    // Ритуалы всех уроков сразу одним запросом, вместо запроса на каждый урок (SCRUM-614)
    List<NeuroRitual> findByModuleItemIdIn(Collection<Long> itemIds);
}