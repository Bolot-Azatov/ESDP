package org.test.esdp.service;

import org.test.esdp.dto.RevenueCourseRow;
import org.test.esdp.dto.RevenueMonthRow;

import java.util.List;

public interface RevenueService {

    List<RevenueMonthRow> getMonthly();

    RevenueMonthRow getTotal(List<RevenueMonthRow> rows);

    List<RevenueCourseRow> getByCourse();
}
