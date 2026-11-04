package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseText;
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

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.test.esdp.service.TranslationRules.orBase;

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

            if (moduleTranslation != null) {
                texts.putModule(module.getId(), new ModuleText(
                        orBase(moduleTranslation.getTitle(), module.getTitle()),
                        orBase(moduleTranslation.getGoal(), module.getGoal())
                ));
            }

            for (ModuleItem item : view.getItems()) {
                ModuleItemTranslation translation = itemTranslations.get(item.getId());
                if (!TranslationRules.isComplete(item, translation)) {
                    continue;
                }
                texts.putItem(item.getId(), new ItemText(
                        translation.getTitle(),
                        translation.getContent(),
                        orBase(translation.getVideoUrl(), item.getVideoUrl()),
                        orBase(translation.getAttachmentUrl(), item.getAttachmentUrl()),
                        true
                ));
            }
        }

        return texts;
    }

    @Override
    @Transactional(readOnly = true)
    public String getCourseTitle(Course course, ContentLanguage language) {
        return getCourseText(course, language).getTitle();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseText getCourseText(Course course, ContentLanguage language) {
        CourseTranslation translation = language.isBase()
                ? null
                : courseTranslationRepository.findByCourseIdAndLang(course.getId(), language.getCode()).orElse(null);
        return toText(course, translation);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, CourseText> getCourseTexts(Collection<Course> courses, ContentLanguage language) {
        Map<Long, CourseTranslation> translations = language.isBase()
                ? Map.of()
                : courseTranslationRepository
                        .findByCourseIdInAndLang(courses.stream().map(Course::getId).toList(), language.getCode())
                        .stream()
                        .collect(Collectors.toMap(t -> t.getCourse().getId(), Function.identity()));

        Map<Long, CourseText> texts = new HashMap<>();
        for (Course course : courses) {
            texts.put(course.getId(), toText(course, translations.get(course.getId())));
        }
        return texts;
    }

    private CourseText toText(Course course, CourseTranslation translation) {
        CourseTranslation t = translation != null ? translation : new CourseTranslation();
        return new CourseText(
                orBase(t.getTitle(), course.getTitle()),
                orBase(t.getDescription(), course.getDescription()),
                orBase(t.getAudience(), course.getAudience()),
                orBase(t.getProblems(), course.getProblems()),
                orBase(t.getResults(), course.getResults()),
                orBase(t.getFormatInfo(), course.getFormatInfo()),
                orBase(t.getDurationInfo(), course.getDurationInfo()),
                orBase(t.getMaterialsInfo(), course.getMaterialsInfo()),
                orBase(t.getCuratorInfo(), course.getCuratorInfo()),
                orBase(t.getCertificateRules(), course.getCertificateRules())
        );
    }
}
