package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.exception.CourseAccessDeniedException;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.service.AccessService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccessServiceImpl implements AccessService {

    private final EnrollmentRepository enrollmentRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public boolean hasAccess(User user, Long courseId) {

        if (user == null || courseId == null) {
            return false;
        }

        if (user.getRole() == User.Role.ADMIN) {
            return true;
        }

        Optional<Enrollment> enrollmentOpt = enrollmentRepository.findByUserIdAndCourseId(user.getId(), courseId);
        if (enrollmentOpt.isEmpty()) {
            return false;
        }

        Enrollment enrollment = enrollmentOpt.get();
        return enrollment.getStatus() == Enrollment.Status.ACTIVE
                && enrollment.getAccessEndDate().isAfter(LocalDateTime.now(clock));
    }

    @Override
    @Transactional(readOnly = true)
    public void checkAccess(User user, Long courseId) {
        if (!hasAccess(user, courseId)) {
            log.warn("Отказ в доступе: пользователь {} не имеет доступа к курсу {}",
                    user != null ? user.getEmail() : "anonymous", courseId);
            throw new CourseAccessDeniedException(courseId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Enrollment> getActiveEnrollments(User user) {
        if (user == null) {
            return List.of();
        }

        LocalDateTime now = LocalDateTime.now(clock);
        return enrollmentRepository.findByUserIdOrderByUpdatedAtDesc(user.getId())
                .stream()
                .filter(e -> e.getStatus() == Enrollment.Status.ACTIVE && e.getAccessEndDate().isAfter(now))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, LocalDateTime> getAccessEndDates(User user) {
        return getActiveEnrollments(user).stream()
                .collect(Collectors.toMap(
                        e -> e.getCourse().getId(),
                        Enrollment::getAccessEndDate,
                        (existing, replacement) -> existing
                ));
    }
}