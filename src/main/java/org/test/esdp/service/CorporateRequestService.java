package org.test.esdp.service;

import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.model.Course;

import java.util.List;

public interface CorporateRequestService {

    void createRequest(CorporateRequestForm form);

    List<Course> getCourses();
}