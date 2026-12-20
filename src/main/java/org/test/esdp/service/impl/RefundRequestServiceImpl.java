package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.RefundGraceView;
import org.test.esdp.exception.RefundRequestException;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.RefundRequest;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.RefundRequestRepository;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.RefundRequestService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefundRequestServiceImpl implements RefundRequestService {

    // Льготные условия возврата из оферты
    static final int GRACE_DAYS = 7;
    static final int GRACE_PROGRESS_PERCENT = 10;

    static final int MAX_TEXT_LENGTH = 2000;

    // Пока заявка новая или одобрена, вторую по тому же заказу отправить нельзя
    private static final Set<RefundRequest.Status> ACTIVE = EnumSet.of(RefundRequest.Status.NEW, RefundRequest.Status.APPROVED);

    private final RefundRequestRepository refundRequestRepository;
    private final OrderRepository orderRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final ProgressService progressService;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Order getOwnOrder(User student, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));
        if (student == null || order.getUser() == null || !order.getUser().getId().equals(student.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден");
        }
        return order;
    }

    @Override
    @Transactional
    public RefundRequest create(User student, Long orderId, String reason) {
        Order order = getOwnOrder(student, orderId);

        String cleanReason = reason == null ? "" : reason.trim();
        if (cleanReason.isEmpty()) {
            throw new RefundRequestException("cabinet.refund.error.reasonRequired");
        }
        if (cleanReason.length() > MAX_TEXT_LENGTH) {
            throw new RefundRequestException("cabinet.refund.error.reasonTooLong");
        }
        if (order.getStatus() != Order.OrderStatus.PAID) {
            throw new RefundRequestException("cabinet.refund.error.notPaid");
        }
        if (refundRequestRepository.existsByOrderIdAndStatusIn(order.getId(), ACTIVE)) {
            throw new RefundRequestException("cabinet.refund.error.active");
        }

        RefundRequest request = RefundRequest.builder()
                .order(order)
                .user(order.getUser())
                .reason(cleanReason)
                .build();
        try {
            RefundRequest saved = refundRequestRepository.saveAndFlush(request);
            log.info("Ученик id={} отправил заявку на возврат #{} по заказу #{}", student.getId(), saved.getId(), order.getId());
            return saved;
        } catch (DataIntegrityViolationException e) {
            // Вторая заявка в ту же секунду (двойной клик): её не пускает уникальный индекс в базе
            throw new RefundRequestException("cabinet.refund.error.active");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefundRequest> getHistory(Order order) {
        return refundRequestRepository.findByOrderIdOrderByCreatedAtDesc(order.getId());
    }

    @Override
    public boolean canRequest(Order order, List<RefundRequest> history) {
        if (order.getStatus() != Order.OrderStatus.PAID) {
            return false;
        }
        for (RefundRequest request : history) {
            if (ACTIVE.contains(request.getStatus())) {
                return false;
            }
        }
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, RefundRequest> getLatestByOrder(User student) {
        Map<Long, RefundRequest> latest = new LinkedHashMap<>();
        for (RefundRequest request : refundRequestRepository.findByUserIdOrderByCreatedAtDesc(student.getId())) {
            latest.putIfAbsent(request.getOrder().getId(), request);
        }
        return latest;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RefundRequest> getPage(RefundRequest.Status status, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return status == null
                ? refundRequestRepository.findAllBy(pageable)
                : refundRequestRepository.findByStatus(status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public RefundRequest get(Long id) {
        return refundRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка на возврат не найдена"));
    }

    @Override
    @Transactional
    public void approve(Long id, User admin, String comment) {
        review(id, admin, comment, RefundRequest.Status.APPROVED);
    }

    @Override
    @Transactional
    public void reject(Long id, User admin, String comment) {
        if (comment == null || comment.isBlank()) {
            throw new RefundRequestException("admin.refund.error.commentRequired");
        }
        review(id, admin, comment, RefundRequest.Status.REJECTED);
    }

    private void review(Long id, User admin, String comment, RefundRequest.Status decision) {
        RefundRequest request = get(id);
        if (request.getStatus() != RefundRequest.Status.NEW) {
            throw new RefundRequestException("admin.refund.error.notNew");
        }
        String cleanComment = comment == null ? "" : comment.trim();
        if (cleanComment.length() > MAX_TEXT_LENGTH) {
            throw new RefundRequestException("admin.refund.error.commentTooLong");
        }

        request.setStatus(decision);
        request.setAdminComment(cleanComment.isEmpty() ? null : cleanComment);
        request.setReviewedBy(admin);
        request.setReviewedAt(LocalDateTime.now(clock));
        refundRequestRepository.save(request);
        log.info("Администратор id={} {} заявку на возврат #{}", admin != null ? admin.getId() : null,
                decision == RefundRequest.Status.APPROVED ? "одобрил" : "отклонил", id);
    }

    @Override
    @Transactional(readOnly = true)
    public RefundGraceView checkGrace(Order order) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime paidAt = order.getPaidAt() != null ? order.getPaidAt() : order.getCreatedAt();
        long days = paidAt != null ? Math.max(ChronoUnit.DAYS.between(paidAt, now), 0) : 0;
        boolean daysOk = paidAt != null && !now.isAfter(paidAt.plusDays(GRACE_DAYS));

        Integer percent = null;
        if (order.getCourse() != null && order.getUser() != null) {
            Long courseId = order.getCourse().getId();
            Optional<Enrollment> enrollment = enrollmentRepository.findByUserIdAndCourseId(order.getUser().getId(), courseId);
            percent = enrollment
                    .map(e -> progressService.getProgressPercent(e, courseService.getStructure(courseId)))
                    .orElse(0);
        }
        boolean progressOk = percent == null || percent <= GRACE_PROGRESS_PERCENT;

        return new RefundGraceView(days, percent, GRACE_DAYS, GRACE_PROGRESS_PERCENT, daysOk, progressOk);
    }
}
