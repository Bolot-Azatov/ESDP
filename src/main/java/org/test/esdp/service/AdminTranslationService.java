package org.test.esdp.service;

import org.test.esdp.dto.CourseTranslationForm;
import org.test.esdp.dto.ItemTranslationForm;
import org.test.esdp.dto.ModuleTranslationForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.TranslationStatus;

import java.util.Map;

public interface AdminTranslationService {

    CourseTranslationForm getCourseForm(Long courseId, ContentLanguage language);

    TranslationStatus saveCourse(Long courseId, ContentLanguage language, CourseTranslationForm form);

    void deleteCourse(Long courseId, ContentLanguage language);

    ModuleTranslationForm getModuleForm(Long moduleId, ContentLanguage language);

    TranslationStatus saveModule(Long moduleId, ContentLanguage language, ModuleTranslationForm form);

    void deleteModule(Long moduleId, ContentLanguage language);

    ItemTranslationForm getItemForm(Long itemId, ContentLanguage language);

    TranslationStatus saveItem(Long itemId, ContentLanguage language, ItemTranslationForm form);

    void deleteItem(Long itemId, ContentLanguage language);

    Map<String, TranslationStatus> getCourseStatuses(Long courseId);

    Map<String, Map<String, TranslationStatus>> getModuleStatuses(Long courseId);

    Map<String, Map<String, TranslationStatus>> getItemStatuses(Long moduleId);
}
