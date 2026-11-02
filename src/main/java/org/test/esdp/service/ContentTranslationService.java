package org.test.esdp.service;

import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;

public interface ContentTranslationService {

    CourseTexts getTexts(CourseStructure structure, ContentLanguage language);

    String getCourseTitle(Course course, ContentLanguage language);
}
