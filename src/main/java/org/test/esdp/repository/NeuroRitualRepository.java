package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.NeuroRitual;

import java.util.Optional;

public interface NeuroRitualRepository extends JpaRepository<NeuroRitual, Long> {

    Optional<NeuroRitual> findByModuleItemId(Long itemId);
}