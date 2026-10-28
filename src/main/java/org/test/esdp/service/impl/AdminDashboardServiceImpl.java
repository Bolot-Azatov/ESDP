
package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.AdminDashboardStats;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.FeedbackMessage;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.service.AdminDashboardService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.FeedbackService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserService userService;
    private final OrderService orderService;
    private final EnrollmentService enrollmentService;
    private final FeedbackService feedbackService;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardStats getStats() {

        long totalUsers = 0;
        long totalStudents = 0;
        long pendingOrders = 0;
        long paidOrders = 0;
        long activeEnrollments = 0;
        long feedbackLast7Days = 0;

        Map<String, BigDecimal> revenueByCurrency = new TreeMap<>();

        for (User user : userService.findAllForDashboard()) {
            totalUsers++;

            if (user.getRole() == User.Role.STUDENT) {
                totalStudents++;
            }
        }

        for (Order order : orderService.findAll()) {

            if (order.getStatus() == Order.OrderStatus.PENDING) {
                pendingOrders++;
            }

            if (order.getStatus() == Order.OrderStatus.PAID) {
                paidOrders++;

                String currency = order.getCurrency();
                BigDecimal amount = order.getAmount();

                BigDecimal currentAmount =
                        revenueByCurrency.getOrDefault(
                                currency,
                                BigDecimal.ZERO
                        );

                revenueByCurrency.put(
                        currency,
                        currentAmount.add(amount)
                );
            }
        }

        for (Enrollment enrollment :
                enrollmentService.findAllForDashboard()) {

            if (enrollment.getStatus() == Enrollment.Status.ACTIVE) {
                activeEnrollments++;
            }
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sevenDaysAgo = now.minusDays(7);

        for (FeedbackMessage feedback :
                feedbackService.findAllForDashboard()) {

            LocalDateTime createdAt = feedback.getCreatedAt();

            if (createdAt != null
                    && !createdAt.isBefore(sevenDaysAgo)
                    && !createdAt.isAfter(now)) {

                feedbackLast7Days++;
            }
        }

        return new AdminDashboardStats(
                totalUsers,
                totalStudents,
                pendingOrders,
                paidOrders,
                activeEnrollments,
                feedbackLast7Days,
                revenueByCurrency
        );
    }
}
