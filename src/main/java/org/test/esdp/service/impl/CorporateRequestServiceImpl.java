package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Course;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.service.CorporateRequestService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CorporateRequestServiceImpl implements CorporateRequestService {

    private final CorporateRequestRepository corporateRequestRepository;
    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public void createRequest(CorporateRequestForm form) {
        if (form.getHoneypot() != null && !form.getHoneypot().isBlank()) {
            log.warn("Корпоративная заявка отклонена: заполнено поле-ловушка");
            return;
        }

        Course course = null;
        if (form.getCourseId() != null) {
            course = courseRepository.findById(form.getCourseId()).orElse(null);
        }

        CorporateRequest request = CorporateRequest.builder()
                .companyName(form.getCompanyName().trim())
                .contactName(form.getContactName().trim())
                .email(form.getEmail().trim().toLowerCase())
                .phone(clean(form.getPhone()))
                .employeesCount(form.getEmployeesCount())
                .course(course)
                .message(clean(form.getMessage()))
                .status(CorporateRequest.Status.NEW)
                .build();

        corporateRequestRepository.save(request);
        log.info("Сохранена корпоративная заявка от компании: {}", request.getCompanyName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> getCourses() {
        return courseRepository.findByIsPublishedTrueOrderBySortOrderAsc();
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}