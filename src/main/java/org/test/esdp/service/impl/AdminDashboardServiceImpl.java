package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.AdminDashboardStats;
import org.test.esdp.dto.MonthlyPaymentsBar;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Course;
import org.test.esdp.model.CourseTranslation;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.CourseTranslationRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.FeedbackMessageRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.AdminDashboardService;
import org.test.esdp.service.TranslationRules;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final int CHART_MONTHS = 6;
    private static final int DAYS_30 = 30;

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final FeedbackMessageRepository feedbackMessageRepository;
    private final CorporateRequestRepository corporateRequestRepository;
    private final CourseRepository courseRepository;
    private final CourseTranslationRepository courseTranslationRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardStats getStats() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthAgo = now.minusDays(DAYS_30);

        long totalUsers = userRepository.count();
        long totalStudents = userRepository.countByRole(User.Role.STUDENT);
        long pendingOrders = orderRepository.countByStatus(Order.OrderStatus.PENDING);
        long paidOrders = orderRepository.countByStatus(Order.OrderStatus.PAID);
        long activeEnrollments = enrollmentRepository.countByStatusAndAccessEndDateAfter(Enrollment.Status.ACTIVE, now);
        long feedbackLast7Days = feedbackMessageRepository.countByCreatedAtBetween(now.minusDays(7), now);

        long newUsersLast30Days = userRepository.countByCreatedAtAfter(monthAgo);
        long newStudentsLast30Days = userRepository.countByRoleAndCreatedAtAfter(User.Role.STUDENT, monthAgo);
        long paidOrdersLast30Days = orderRepository.countByStatusAndUpdatedAtAfter(Order.OrderStatus.PAID, monthAgo);
        long activeEnrollmentsLast30Days = enrollmentRepository
                .countByStatusAndAccessEndDateAfterAndCreatedAtAfter(Enrollment.Status.ACTIVE, now, monthAgo);

        long newCorporateRequests = corporateRequestRepository.countByStatus(CorporateRequest.Status.NEW);
        long enrollmentsWithoutCurator = enrollmentRepository
                .countByStatusAndAccessEndDateAfterAndAssignedCuratorIsNull(Enrollment.Status.ACTIVE, now);

        TranslationCheck translationCheck = checkTranslations();
        List<MonthlyPaymentsBar> monthlyPayments = buildMonthlyPayments(YearMonth.from(now));

        Map<String, BigDecimal> revenueByCurrency = new TreeMap<>();
        List<Object[]> rows = orderRepository.sumAmountByCurrency(Order.OrderStatus.PAID);
        for (Object[] row : rows) {
            String currency = (String) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            if (currency != null && amount != null) {
                revenueByCurrency.put(currency, amount);
            }
        }

        return AdminDashboardStats.builder()
                .totalUsers(totalUsers)
                .totalStudents(totalStudents)
                .pendingOrders(pendingOrders)
                .paidOrders(paidOrders)
                .activeEnrollments(activeEnrollments)
                .feedbackLast7Days(feedbackLast7Days)
                .newUsersLast30Days(newUsersLast30Days)
                .newStudentsLast30Days(newStudentsLast30Days)
                .paidOrdersLast30Days(paidOrdersLast30Days)
                .activeEnrollmentsLast30Days(activeEnrollmentsLast30Days)
                .newCorporateRequests(newCorporateRequests)
                .enrollmentsWithoutCurator(enrollmentsWithoutCurator)
                .incompleteTranslationsCount(translationCheck.count)
                .firstIncompleteTranslationUrl(translationCheck.firstUrl)
                .firstIncompleteTranslationCourseTitle(translationCheck.firstCourseTitle)
                .monthlyPayments(monthlyPayments)
                .revenueByCurrency(revenueByCurrency)
                .build();
    }

    private List<MonthlyPaymentsBar> buildMonthlyPayments(YearMonth current) {
        List<YearMonth> months = new ArrayList<>(CHART_MONTHS);
        List<Long> counts = new ArrayList<>(CHART_MONTHS);
        long max = 0;

        for (int i = CHART_MONTHS - 1; i >= 0; i--) {
            YearMonth ym = current.minusMonths(i);
            LocalDateTime from = ym.atDay(1).atStartOfDay();
            LocalDateTime to = ym.plusMonths(1).atDay(1).atStartOfDay();
            long count = orderRepository.countByStatusAndUpdatedAtGreaterThanEqualAndUpdatedAtLessThan(
                    Order.OrderStatus.PAID, from, to);
            months.add(ym);
            counts.add(count);
            if (count > max) {
                max = count;
            }
        }

        List<MonthlyPaymentsBar> bars = new ArrayList<>(CHART_MONTHS);
        for (int i = 0; i < months.size(); i++) {
            long count = counts.get(i);
            int percent = 0;
            if (max > 0 && count > 0) {
                percent = Math.max(8, (int) Math.round(count * 100.0 / max));
            }
            bars.add(new MonthlyPaymentsBar(months.get(i), count, percent));
        }
        return bars;
    }

    private TranslationCheck checkTranslations() {
        List<Course> courses = courseRepository.findAllByOrderBySortOrderAsc();
        if (courses.isEmpty()) {
            return new TranslationCheck(0, null, null);
        }

        Map<Long, Map<String, CourseTranslation>> byCourse = new HashMap<>();
        for (CourseTranslation t : courseTranslationRepository.findAll()) {
            if (t.getCourse() != null && t.getLang() != null) {
                byCourse.computeIfAbsent(t.getCourse().getId(), k -> new HashMap<>())
                        .put(t.getLang(), t);
            }
        }

        long count = 0;
        String firstUrl = null;
        String firstTitle = null;

        for (Course course : courses) {
            Map<String, CourseTranslation> courseTranslations = byCourse.getOrDefault(course.getId(), Map.of());
            boolean hasIncomplete = false;
            for (ContentLanguage language : ContentLanguage.translations()) {
                CourseTranslation translation = courseTranslations.get(language.getCode());
                if (!TranslationRules.isComplete(course, translation)) {
                    hasIncomplete = true;
                    if (firstUrl == null) {
                        firstUrl = "/admin/courses/" + course.getId() + "/translations/" + language.getCode();
                        firstTitle = course.getTitle();
                    }
                }
            }
            if (hasIncomplete) {
                count++;
            }
        }

        return new TranslationCheck(count, firstUrl, firstTitle);
    }

    private record TranslationCheck(long count, String firstUrl, String firstCourseTitle) {
    }
}