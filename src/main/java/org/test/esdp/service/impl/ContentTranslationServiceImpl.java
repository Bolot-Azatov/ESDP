package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.dto.ItemText;
import org.test.esdp.dto.ModuleText;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.CourseTranslation;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.ModuleItemTranslation;
import org.test.esdp.model.ModuleTranslation;
import org.test.esdp.repository.CourseTranslationRepository;
import org.test.esdp.repository.ModuleItemTranslationRepository;
import org.test.esdp.repository.ModuleTranslationRepository;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.TranslationRules;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentTranslationServiceImpl implements ContentTranslationService {

    private final CourseTranslationRepository courseTranslationRepository;
    private final ModuleTranslationRepository moduleTranslationRepository;
    private final ModuleItemTranslationRepository moduleItemTranslationRepository;

    @Override
    @Transactional(readOnly = true)
    public CourseTexts getTexts(CourseStructure structure, ContentLanguage language) {
        Course course = structure.getCourse();

        if (language.isBase()) {
            return new CourseTexts(language, course.getTitle());
        }

        String lang = language.getCode();

        CourseTexts texts = new CourseTexts(language, getCourseTitle(course, language));

        Map<Long, ModuleTranslation> moduleTranslations = moduleTranslationRepository
                .findByModuleCourseIdAndLang(course.getId(), lang).stream()
                .collect(Collectors.toMap(t -> t.getModule().getId(), Function.identity()));

        Map<Long, ModuleItemTranslation> itemTranslations = moduleItemTranslationRepository
                .findByItemModuleCourseIdAndLang(course.getId(), lang).stream()
                .collect(Collectors.toMap(t -> t.getItem().getId(), Function.identity()));

        for (ModuleView view : structure.getModules()) {
            Module module = view.getModule();
            ModuleTranslation moduleTranslation = moduleTranslations.get(module.getId());

            if (!TranslationRules.isComplete(module, moduleTranslation, view.getItems(), itemTranslations)) {
                continue;
            }

            texts.putModule(module.getId(),
                    new ModuleText(moduleTranslation.getTitle(), moduleTranslation.getGoal(), true));

            for (ModuleItem item : view.getItems()) {
                ModuleItemTranslation translation = itemTranslations.get(item.getId());
                texts.putItem(item.getId(), new ItemText(
                        translation.getTitle(),
                        translation.getContent(),
                        TranslationRules.orBase(translation.getVideoUrl(), item.getVideoUrl()),
                        TranslationRules.orBase(translation.getAttachmentUrl(), item.getAttachmentUrl())
                ));
            }
        }

        return texts;
    }

    @Override
    @Transactional(readOnly = true)
    public String getCourseTitle(Course course, ContentLanguage language) {
        if (language.isBase()) {
            return course.getTitle();
        }

        return courseTranslationRepository.findByCourseIdAndLang(course.getId(), language.getCode())
                .filter(translation -> TranslationRules.isComplete(course, translation))
                .map(CourseTranslation::getTitle)
                .orElse(course.getTitle());
    }
}
