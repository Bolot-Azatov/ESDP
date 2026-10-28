
package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@AllArgsConstructor
public class AdminDashboardStats {

    private long totalUsers;
    private long totalStudents;
    private long pendingOrders;
    private long paidOrders;
    private long activeEnrollments;
    private long feedbackLast7Days;

    private Map<String, BigDecimal> revenueByCurrency;
}
