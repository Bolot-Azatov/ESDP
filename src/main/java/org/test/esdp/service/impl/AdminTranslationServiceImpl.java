package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseTranslationForm;
import org.test.esdp.dto.ItemTranslationForm;
import org.test.esdp.dto.ModuleTranslationForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.CourseTranslation;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.ModuleItemTranslation;
import org.test.esdp.model.ModuleTranslation;
import org.test.esdp.model.TranslationStatus;
import org.test.esdp.util.VideoUrls;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.CourseTranslationRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.repository.ModuleItemTranslationRepository;
import org.test.esdp.repository.ModuleRepository;
import org.test.esdp.repository.ModuleTranslationRepository;
import org.test.esdp.service.AdminTranslationService;
import org.test.esdp.service.TranslationRules;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.test.esdp.service.TranslationRules.hasText;

@Service
@RequiredArgsConstructor
public class AdminTranslationServiceImpl implements AdminTranslationService {

    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final ModuleItemRepository moduleItemRepository;
    private final CourseTranslationRepository courseTranslationRepository;
    private final ModuleTranslationRepository moduleTranslationRepository;
    private final ModuleItemTranslationRepository moduleItemTranslationRepository;

    @Override
    @Transactional(readOnly = true)
    public CourseTranslationForm getCourseForm(Long courseId, ContentLanguage language) {
        CourseTranslationForm form = new CourseTranslationForm();
        courseTranslationRepository.findByCourseIdAndLang(courseId, language.getCode()).ifPresent(translation -> {
            form.setTitle(translation.getTitle());
            form.setDescription(translation.getDescription());
            form.setAudience(translation.getAudience());
            form.setProblems(translation.getProblems());
            form.setResults(translation.getResults());
            form.setFormatInfo(translation.getFormatInfo());
            form.setDurationInfo(translation.getDurationInfo());
            form.setMaterialsInfo(translation.getMaterialsInfo());
            form.setCuratorInfo(translation.getCuratorInfo());
            form.setCertificateRules(translation.getCertificateRules());
        });
        return form;
    }

    @Override
    @Transactional
    public TranslationStatus saveCourse(Long courseId, ContentLanguage language, CourseTranslationForm form) {
        Course course = getCourse(courseId);
        CourseTranslation translation = courseTranslationRepository
                .findByCourseIdAndLang(courseId, language.getCode())
                .orElseGet(() -> CourseTranslation.builder().course(course).lang(language.getCode()).build());
        translation.setTitle(clean(form.getTitle()));
        translation.setDescription(clean(form.getDescription()));
        translation.setAudience(clean(form.getAudience()));
        translation.setProblems(clean(form.getProblems()));
        translation.setResults(clean(form.getResults()));
        translation.setFormatInfo(clean(form.getFormatInfo()));
        translation.setDurationInfo(clean(form.getDurationInfo()));
        translation.setMaterialsInfo(clean(form.getMaterialsInfo()));
        translation.setCuratorInfo(clean(form.getCuratorInfo()));
        translation.setCertificateRules(clean(form.getCertificateRules()));

        if (!hasAnyText(translation)) {
            deleteCourse(courseId, language);
            return TranslationStatus.NONE;
        }

        courseTranslationRepository.save(translation);
        return courseStatus(course, translation);
    }

    @Override
    @Transactional
    public void deleteCourse(Long courseId, ContentLanguage language) {
        courseTranslationRepository.findByCourseIdAndLang(courseId, language.getCode())
                .ifPresent(courseTranslationRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleTranslationForm getModuleForm(Long moduleId, ContentLanguage language) {
        ModuleTranslationForm form = new ModuleTranslationForm();
        moduleTranslationRepository.findByModuleIdAndLang(moduleId, language.getCode()).ifPresent(translation -> {
            form.setTitle(translation.getTitle());
            form.setGoal(translation.getGoal());
        });
        return form;
    }

    @Override
    @Transactional
    public TranslationStatus saveModule(Long moduleId, ContentLanguage language, ModuleTranslationForm form) {
        Module module = getModule(moduleId);
        String title = clean(form.getTitle());
        String goal = clean(form.getGoal());

        if (title == null && goal == null) {
            deleteModule(moduleId, language);
        } else {
            ModuleTranslation translation = moduleTranslationRepository
                    .findByModuleIdAndLang(moduleId, language.getCode())
                    .orElseGet(() -> ModuleTranslation.builder().module(module).lang(language.getCode()).build());
            translation.setTitle(title);
            translation.setGoal(goal);
            moduleTranslationRepository.save(translation);
        }

        return getModuleStatuses(module.getCourse().getId())
                .get(String.valueOf(moduleId))
                .get(language.getCode());
    }

    @Override
    @Transactional
    public void deleteModule(Long moduleId, ContentLanguage language) {
        moduleTranslationRepository.findByModuleIdAndLang(moduleId, language.getCode())
                .ifPresent(moduleTranslationRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public ItemTranslationForm getItemForm(Long itemId, ContentLanguage language) {
        ItemTranslationForm form = new ItemTranslationForm();
        moduleItemTranslationRepository.findByItemIdAndLang(itemId, language.getCode()).ifPresent(translation -> {
            form.setTitle(translation.getTitle());
            form.setContent(translation.getContent());
            form.setVideoUrl(translation.getVideoUrl());
            form.setAttachmentUrl(translation.getAttachmentUrl());
        });
        return form;
    }

    @Override
    @Transactional
    public TranslationStatus saveItem(Long itemId, ContentLanguage language, ItemTranslationForm form) {
        ModuleItem item = getItem(itemId);
        String title = clean(form.getTitle());
        String content = clean(form.getContent());
        String videoUrl = VideoUrls.normalize(form.getVideoUrl());
        String attachmentUrl = clean(form.getAttachmentUrl());

        if (title == null && content == null && videoUrl == null && attachmentUrl == null) {
            deleteItem(itemId, language);
            return TranslationStatus.NONE;
        }

        ModuleItemTranslation translation = moduleItemTranslationRepository
                .findByItemIdAndLang(itemId, language.getCode())
                .orElseGet(() -> ModuleItemTranslation.builder().item(item).lang(language.getCode()).build());
        translation.setTitle(title);
        translation.setContent(content);
        translation.setVideoUrl(videoUrl);
        translation.setAttachmentUrl(attachmentUrl);
        moduleItemTranslationRepository.save(translation);

        return itemStatus(item, translation);
    }

    @Override
    @Transactional
    public void deleteItem(Long itemId, ContentLanguage language) {
        moduleItemTranslationRepository.findByItemIdAndLang(itemId, language.getCode())
                .ifPresent(moduleItemTranslationRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, TranslationStatus> getCourseStatuses(Long courseId) {
        Course course = getCourse(courseId);
        Map<String, CourseTranslation> translations = courseTranslationRepository.findByCourseId(courseId).stream()
                .collect(Collectors.toMap(CourseTranslation::getLang, Function.identity()));

        Map<String, TranslationStatus> statuses = new LinkedHashMap<>();
        for (ContentLanguage language : ContentLanguage.translations()) {
            statuses.put(language.getCode(), courseStatus(course, translations.get(language.getCode())));
        }
        return statuses;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Map<String, TranslationStatus>> getModuleStatuses(Long courseId) {
        Course course = getCourse(courseId);
        List<ModuleTranslation> moduleTranslations = moduleTranslationRepository.findByModuleCourseId(courseId);
        List<ModuleItemTranslation> itemTranslations = moduleItemTranslationRepository.findByItemModuleCourseId(courseId);

        Map<String, Map<String, TranslationStatus>> statuses = new HashMap<>();
        for (Module module : course.getModules()) {
            List<ModuleItem> activeItems = module.getItems().stream()
                    .filter(item -> Boolean.TRUE.equals(item.getIsActive()))
                    .toList();

            Map<String, TranslationStatus> byLanguage = new LinkedHashMap<>();
            for (ContentLanguage language : ContentLanguage.translations()) {
                String lang = language.getCode();

                ModuleTranslation moduleTranslation = moduleTranslations.stream()
                        .filter(t -> t.getLang().equals(lang) && t.getModule().getId().equals(module.getId()))
                        .findFirst()
                        .orElse(null);

                Map<Long, ModuleItemTranslation> moduleItemTranslations = itemTranslations.stream()
                        .filter(t -> t.getLang().equals(lang) && t.getItem().getModule().getId().equals(module.getId()))
                        .collect(Collectors.toMap(t -> t.getItem().getId(), Function.identity()));

                TranslationStatus status;
                if (TranslationRules.isComplete(module, moduleTranslation, activeItems, moduleItemTranslations)) {
                    status = TranslationStatus.READY;
                } else if (hasAnyText(moduleTranslation)
                        || moduleItemTranslations.values().stream().anyMatch(this::hasAnyText)) {
                    status = TranslationStatus.PARTIAL;
                } else {
                    status = TranslationStatus.NONE;
                }
                byLanguage.put(lang, status);
            }
            statuses.put(String.valueOf(module.getId()), byLanguage);
        }
        return statuses;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Map<String, TranslationStatus>> getItemStatuses(Long moduleId) {
        Module module = getModule(moduleId);
        List<ModuleItemTranslation> translations = moduleItemTranslationRepository.findByItemModuleId(moduleId);

        Map<String, Map<String, TranslationStatus>> statuses = new HashMap<>();
        for (ModuleItem item : module.getItems()) {
            Map<String, TranslationStatus> byLanguage = new LinkedHashMap<>();
            for (ContentLanguage language : ContentLanguage.translations()) {
                ModuleItemTranslation translation = translations.stream()
                        .filter(t -> t.getLang().equals(language.getCode()) && t.getItem().getId().equals(item.getId()))
                        .findFirst()
                        .orElse(null);
                byLanguage.put(language.getCode(), itemStatus(item, translation));
            }
            statuses.put(String.valueOf(item.getId()), byLanguage);
        }
        return statuses;
    }

    private TranslationStatus courseStatus(Course course, CourseTranslation translation) {
        if (TranslationRules.isComplete(course, translation)) {
            return TranslationStatus.READY;
        }
        return hasAnyText(translation) ? TranslationStatus.PARTIAL : TranslationStatus.NONE;
    }

    private TranslationStatus itemStatus(ModuleItem item, ModuleItemTranslation translation) {
        if (TranslationRules.isComplete(item, translation)) {
            return TranslationStatus.READY;
        }
        return hasAnyText(translation) ? TranslationStatus.PARTIAL : TranslationStatus.NONE;
    }

    private boolean hasAnyText(CourseTranslation translation) {
        return translation != null
                && (hasText(translation.getTitle()) || hasText(translation.getDescription())
                || hasText(translation.getAudience()) || hasText(translation.getProblems())
                || hasText(translation.getResults()) || hasText(translation.getFormatInfo())
                || hasText(translation.getDurationInfo()) || hasText(translation.getMaterialsInfo())
                || hasText(translation.getCuratorInfo()) || hasText(translation.getCertificateRules()));
    }

    private boolean hasAnyText(ModuleTranslation translation) {
        return translation != null && (hasText(translation.getTitle()) || hasText(translation.getGoal()));
    }

    private boolean hasAnyText(ModuleItemTranslation translation) {
        return translation != null
                && (hasText(translation.getTitle()) || hasText(translation.getContent())
                || hasText(translation.getVideoUrl()) || hasText(translation.getAttachmentUrl()));
    }

    private String clean(String value) {
        return hasText(value) ? value.strip() : null;
    }

    private Course getCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Курс не найден"));
    }

    private Module getModule(Long moduleId) {
        return moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Модуль не найден"));
    }

    private ModuleItem getItem(Long itemId) {
        return moduleItemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Учебный элемент не найден"));
    }
}
