package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Order;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.OrderRepository;

@ControllerAdvice(assignableTypes = {
        AdminArticleController.class,
        AdminCorporateRequestController.class,
        AdminCourseController.class,
        AdminDashboardController.class,
        AdminEnrollmentController.class,
        AdminFeedbackController.class,
        AdminModuleController.class,
        AdminOrderController.class,
        AdminProductController.class,
        AdminQuizController.class,
        AdminRevenueController.class,
        AdminTranslationController.class,
        AdminUserController.class
})
@RequiredArgsConstructor
public class AdminModelAdvice {

    private final ObjectProvider<OrderRepository> orderRepository;
    private final ObjectProvider<CorporateRequestRepository> corporateRequestRepository;

    @ModelAttribute("adminPendingOrdersCount")
    public long pendingOrdersCount() {
        OrderRepository repository = orderRepository.getIfAvailable();
        return repository != null ? repository.countByStatus(Order.OrderStatus.PENDING) : 0L;
    }

    @ModelAttribute("adminNewCorporateCount")
    public long newCorporateCount() {
        CorporateRequestRepository repository = corporateRequestRepository.getIfAvailable();
        return repository != null ? repository.countByStatus(CorporateRequest.Status.NEW) : 0L;
    }
}