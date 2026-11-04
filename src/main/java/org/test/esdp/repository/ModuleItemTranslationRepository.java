package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.ModuleItemTranslation;

import java.util.List;
import java.util.Optional;

public interface ModuleItemTranslationRepository extends JpaRepository<ModuleItemTranslation, Long> {

    Optional<ModuleItemTranslation> findByItemIdAndLang(Long itemId, String lang);

    List<ModuleItemTranslation> findByItemModuleCourseIdAndLang(Long courseId, String lang);

    List<ModuleItemTranslation> findByItemModuleCourseId(Long courseId);

    List<ModuleItemTranslation> findByItemModuleId(Long moduleId);
}
