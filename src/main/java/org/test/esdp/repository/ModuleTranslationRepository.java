package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.ModuleTranslation;

import java.util.List;
import java.util.Optional;

public interface ModuleTranslationRepository extends JpaRepository<ModuleTranslation, Long> {

    Optional<ModuleTranslation> findByModuleIdAndLang(Long moduleId, String lang);

    List<ModuleTranslation> findByModuleCourseIdAndLang(Long courseId, String lang);

    List<ModuleTranslation> findByModuleCourseId(Long courseId);
}
