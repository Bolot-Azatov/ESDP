package org.test.esdp.service;

import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseText;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;

import java.util.Collection;
import java.util.Map;

public interface ContentTranslationService {

    CourseTexts getTexts(CourseStructure structure, ContentLanguage language);

    String getCourseTitle(Course course, ContentLanguage language);

    CourseText getCourseText(Course course, ContentLanguage language);

    Map<Long, CourseText> getCourseTexts(Collection<Course> courses, ContentLanguage language);
}
