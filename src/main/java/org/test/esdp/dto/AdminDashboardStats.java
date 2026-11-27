package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Builder
@AllArgsConstructor
public class AdminDashboardStats {

    private long totalUsers;
    private long totalStudents;
    private long pendingOrders;
    private long paidOrders;
    private long activeEnrollments;
    private long feedbackLast7Days;

    private long newUsersLast30Days;
    private long newStudentsLast30Days;
    private long paidOrdersLast30Days;
    private long activeEnrollmentsLast30Days;

    private long newCorporateRequests;
    private long enrollmentsWithoutCurator;
    private long incompleteTranslationsCount;
    private String firstIncompleteTranslationUrl;
    private String firstIncompleteTranslationCourseTitle;

    private List<MonthlyPaymentsBar> monthlyPayments;
    private Map<String, BigDecimal> revenueByCurrency;
}