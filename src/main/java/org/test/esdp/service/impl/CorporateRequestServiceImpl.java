package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Course;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.service.CorporateRequestService;
import org.test.esdp.service.NotificationService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CorporateRequestServiceImpl implements CorporateRequestService {

    private final CorporateRequestRepository corporateRequestRepository;
    private final CourseRepository courseRepository;
    private final NotificationService notificationService;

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

        CorporateRequest savedRequest = corporateRequestRepository.save(request);

        notificationService.notifyAdmins("telegram.notify.corporate.new", "/admin/corporate-requests");

        log.info("Сохранена корпоративная заявка id={}",
                savedRequest.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> getCourses() {
        return courseRepository.findByIsPublishedTrueOrderBySortOrderAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CorporateRequest> getRequests(CorporateRequest.Status status, int page, int size) {
        if (page < 0) {
            page = 0;
        }

        Page<CorporateRequest> requests = loadPage(status, page, size);

        if (requests.getTotalPages() > 0 && requests.getNumber() >= requests.getTotalPages()) {
            requests = loadPage(status, requests.getTotalPages() - 1, size);
        }

        return requests;
    }

    @Override
    @Transactional
    public void updateStatus(Long requestId, CorporateRequest.Status newStatus) {
        CorporateRequest request = corporateRequestRepository.findById(requestId).orElse(null);
        if (request == null) {
            throw new IllegalArgumentException("Заявка не найдена");
        }

        CorporateRequest.Status currentStatus = request.getStatus();
        boolean allowed = false;

        if (currentStatus == CorporateRequest.Status.NEW && newStatus == CorporateRequest.Status.IN_PROGRESS) {
            allowed = true;
        }
        if (currentStatus == CorporateRequest.Status.IN_PROGRESS && newStatus == CorporateRequest.Status.DONE) {
            allowed = true;
        }

        if (!allowed) {
            throw new IllegalArgumentException("Недопустимый переход статуса: " + currentStatus + " -> " + newStatus);
        }

        request.setStatus(newStatus);
        corporateRequestRepository.save(request);
        log.info("Статус корпоративной заявки #{} изменён: {} -> {}", requestId, currentStatus, newStatus);
    }

    private Page<CorporateRequest> loadPage(CorporateRequest.Status status, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);

        if (status == null) {
            return corporateRequestRepository.findAllByOrderByCreatedAtDescIdDesc(pageRequest);
        }

        return corporateRequestRepository.findByStatusOrderByCreatedAtDescIdDesc(status, pageRequest);
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}