package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.AdminDashboardStats;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.FeedbackMessageRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.AdminDashboardService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final FeedbackMessageRepository feedbackMessageRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardStats getStats() {
        LocalDateTime now = LocalDateTime.now();

        long totalUsers = userRepository.count();
        long totalStudents = userRepository.countByRole(User.Role.STUDENT);
        long pendingOrders = orderRepository.countByStatus(Order.OrderStatus.PENDING);
        long paidOrders = orderRepository.countByStatus(Order.OrderStatus.PAID);
        long activeEnrollments = enrollmentRepository.countByStatusAndAccessEndDateAfter(Enrollment.Status.ACTIVE, now);
        long feedbackLast7Days = feedbackMessageRepository.countByCreatedAtBetween(now.minusDays(7), now);

        Map<String, BigDecimal> revenueByCurrency = new TreeMap<>();
        List<Object[]> rows = orderRepository.sumAmountByCurrency(Order.OrderStatus.PAID);
        for (Object[] row : rows) {
            String currency = (String) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            if (currency != null && amount != null) {
                revenueByCurrency.put(currency, amount);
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