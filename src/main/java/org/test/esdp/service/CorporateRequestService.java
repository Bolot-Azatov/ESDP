package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Course;

import java.util.List;

public interface CorporateRequestService {

    void createRequest(CorporateRequestForm form);

    List<Course> getCourses();

    Page<CorporateRequest> getRequests(CorporateRequest.Status status, int page, int size);

    void updateStatus(Long requestId, CorporateRequest.Status newStatus);
}