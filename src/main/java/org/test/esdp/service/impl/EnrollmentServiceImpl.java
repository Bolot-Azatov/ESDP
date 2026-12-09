package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.EnrollmentAdminView;
import org.test.esdp.model.Company;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.service.CompanyService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.SupportTransferService;
import org.test.esdp.service.UserService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final int PAGE_SIZE = 20;

    private final EnrollmentRepository enrollmentRepository;
    private final UserService userService;
    private final CourseService courseService;
    private final SupportTransferService supportTransferService;
    private final CompanyService companyService;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Optional<Enrollment> findByUserIdAndCourseId(
            Long userId,
            Long courseId
    ) {
        return enrollmentRepository.findByUserIdAndCourseId(
                userId,
                courseId
        );
    }

    @Override
    @Transactional
    public void markOpened(Enrollment enrollment, ModuleItem item) {
        enrollment.setLastOpenedItem(item);
        enrollmentRepository.save(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentAdminView> findForAdmin(Long courseId) {

        List<Enrollment> enrollments;

        if (courseId == null) {
            enrollments =
                    enrollmentRepository.findAllByOrderByCreatedAtDesc();
        } else {
            enrollments =
                    enrollmentRepository.findByCourseIdOrderByCreatedAtDesc(
                            courseId
                    );
        }

        return enrollments.stream()
                .map(EnrollmentAdminView::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EnrollmentAdminView> findForAdmin(
            Long courseId,
            int requestedPage
    ) {

        Page<Enrollment> firstPage = loadEnrollmentPage(
                courseId,
                PageRequest.of(0, PAGE_SIZE)
        );

        int lastPage = Math.max(
                0,
                firstPage.getTotalPages() - 1
        );

        int safePage = Math.max(
                0,
                Math.min(requestedPage, lastPage)
        );

        Page<Enrollment> enrollmentPage;

        if (safePage == 0) {
            enrollmentPage = firstPage;
        } else {
            enrollmentPage = loadEnrollmentPage(
                    courseId,
                    PageRequest.of(safePage, PAGE_SIZE)
            );
        }

        return enrollmentPage.map(EnrollmentAdminView::from);
    }

    private Page<Enrollment> loadEnrollmentPage(
            Long courseId,
            Pageable pageable
    ) {

        if (courseId == null) {
            return enrollmentRepository
                    .findAllByOrderByCreatedAtDesc(pageable);
        }

        return enrollmentRepository
                .findByCourseIdOrderByCreatedAtDesc(
                        courseId,
                        pageable
                );
    }

    @Override
    @Transactional
    public void grantManual(
            String email,
            Long courseId,
            int days,
            Enrollment.SourceType source,
            String companyName
    ) {

        if (source == null
                || source == Enrollment.SourceType.PURCHASE) {

            throw new IllegalArgumentException(
                    "Недопустимый источник доступа"
            );
        }

        if (days < 1) {
            throw new IllegalArgumentException(
                    "Срок должен быть больше нуля"
            );
        }

        User user = userService.getByEmail(
                email.trim().toLowerCase()
        );

        Course course = courseService.getByIdForAdmin(courseId);

        Company company = null;
        if (source == Enrollment.SourceType.CORPORATE && companyName != null && !companyName.isBlank()) {
            company = companyService.findOrCreate(companyName);
        }

        LocalDateTime now = LocalDateTime.now(clock);

        Optional<Enrollment> existing =
                enrollmentRepository.findByUserIdAndCourseId(
                        user.getId(),
                        course.getId()
                );

        if (existing.isPresent()) {

            Enrollment enrollment = existing.get();

            LocalDateTime endDate =
                    enrollment.getAccessEndDate();

            LocalDateTime baseDate =
                    endDate != null && endDate.isAfter(now)
                            ? endDate
                            : now;

            enrollment.setAccessEndDate(
                    baseDate.plusDays(days)
            );

            enrollment.setStatus(Enrollment.Status.ACTIVE);

            enrollment.setSourceType(source);
            enrollment.setCompany(company);

            enrollmentRepository.save(enrollment);

        } else {

            Enrollment enrollment = Enrollment.builder()
                    .user(user)
                    .course(course)
                    .accessStartDate(now)
                    .accessEndDate(now.plusDays(days))
                    .sourceType(source)
                    .company(company)
                    .status(Enrollment.Status.ACTIVE)
                    .build();

            enrollmentRepository.save(enrollment);
        }
    }

    @Override
    @Transactional
    public void toggleBlocked(Long enrollmentId) {

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Доступ не найден")
                );

        if (enrollment.getStatus() == Enrollment.Status.ACTIVE) {

            enrollment.setStatus(Enrollment.Status.BLOCKED);

        } else if (enrollment.getStatus() == Enrollment.Status.BLOCKED) {

            enrollment.setStatus(Enrollment.Status.ACTIVE);

        } else {

            throw new IllegalStateException(
                    "Нельзя переключить статус истёкшего доступа"
            );
        }

        enrollmentRepository.save(enrollment);
    }

    @Override
    @Transactional
    public void assignCurator(Long enrollmentId, Long curatorId) {

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Доступ не найден")
                );

        if (curatorId == null) {

            enrollment.setAssignedCurator(null);

        } else {

            User curator = userService.getById(curatorId);

            if (curator.getRole() != User.Role.CURATOR) {

                throw new IllegalArgumentException(
                        "Назначаемый пользователь должен иметь роль CURATOR"
                );
            }

            enrollment.setAssignedCurator(curator);
        }

        enrollmentRepository.save(enrollment);

        supportTransferService.transferOpenThreads(enrollment, enrollment.getAssignedCurator());
    }

}
