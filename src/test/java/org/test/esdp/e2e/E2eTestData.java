package org.test.esdp.e2e;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.test.esdp.model.Category;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.CategoryRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Idempotent E2E fixtures, invoked by E2eTestBase only. */
public final class E2eTestData {
    private E2eTestData() {}

    public static void seed(JdbcTemplate jdbc,
                            UserRepository users,
                            CategoryRepository categories,
                            CourseRepository courses,
                            EnrollmentRepository enrollments,
                            PasswordEncoder encoder) {
        String database = jdbc.queryForObject("select current_database()", String.class);
        if (!"esdp_e2e".equals(database)) {
            throw new IllegalStateException("E2E fixtures may only run on database esdp_e2e; actual=" + database);
        }

        User student = ensureUser(users, encoder, E2eTestCredentials.STUDENT, User.Role.STUDENT);
        ensureUser(users, encoder, E2eTestCredentials.CURATOR, User.Role.CURATOR);
        ensureUser(users, encoder, E2eTestCredentials.ADMIN, User.Role.ADMIN);

        Category category = categories.findAll().stream()
                .filter(c -> E2eTestCredentials.CATEGORY_CODE.equals(c.getCode()))
                .findFirst().orElseGet(() -> {
                    Category c = new Category();
                    c.setTitle("E2E Tests");
                    c.setCode(E2eTestCredentials.CATEGORY_CODE);
                    c.setSortOrder(9999);
                    return categories.save(c);
                });

        Course course = courses.findAll().stream()
                .filter(c -> E2eTestCredentials.COURSE_TITLE.equals(c.getTitle()))
                .findFirst().orElseGet(() -> courses.save(Course.builder()
                        .category(category)
                        .title(E2eTestCredentials.COURSE_TITLE)
                        .description("Automated E2E test course")
                        .price(BigDecimal.ZERO)
                        .currency("KGS")
                        .accessDurationDays(365)
                        .isPublished(true)
                        .sortOrder(9999)
                        .build()));
        if (!Boolean.TRUE.equals(course.getIsPublished())) {
            course.setIsPublished(true);
            course = courses.save(course);
        }

        Course finalCourse = course;
        Enrollment enrollment = enrollments.findByUserIdAndCourseId(student.getId(), finalCourse.getId())
                .orElseGet(() -> enrollments.save(Enrollment.builder()
                        .user(student)
                        .course(finalCourse)
                        .accessStartDate(LocalDateTime.now().minusDays(1))
                        .accessEndDate(LocalDateTime.now().plusDays(365))
                        .sourceType(Enrollment.SourceType.MANUAL)
                        .status(Enrollment.Status.ACTIVE)
                        .build()));
        if (enrollment.getStatus() != Enrollment.Status.ACTIVE ||
                enrollment.getAccessEndDate().isBefore(LocalDateTime.now().plusDays(1))) {
            enrollment.setStatus(Enrollment.Status.ACTIVE);
            enrollment.setAccessEndDate(LocalDateTime.now().plusDays(365));
            enrollments.save(enrollment);
        }
    }

    private static User ensureUser(UserRepository users, PasswordEncoder encoder, String email, User.Role role) {
        User user = users.findByEmail(email).orElseGet(() -> users.save(User.builder()
                .firstName("E2E")
                .lastName(role.name())
                .email(email)
                .password(encoder.encode(E2eTestCredentials.PASSWORD))
                .role(role)
                .isActive(true)
                .isEmailVerified(true)
                .build()));
        // Keep fixtures deterministic between reruns (never run outside the guarded E2E database).
        user.setRole(role);
        user.setIsActive(true);
        user.setIsEmailVerified(true);
        if (!encoder.matches(E2eTestCredentials.PASSWORD, user.getPassword())) {
            user.setPassword(encoder.encode(E2eTestCredentials.PASSWORD));
        }
        return users.save(user);
    }
}
