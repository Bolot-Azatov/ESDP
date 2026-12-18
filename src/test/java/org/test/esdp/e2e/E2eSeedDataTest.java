package org.test.esdp.e2e;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.UserRepository;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class E2eSeedDataTest extends E2eTestBase {
    @Autowired private UserRepository users;
    @Autowired private CourseRepository courses;
    @Autowired private EnrollmentRepository enrollments;

    @Test
    void threeRolesCanLogInAndStudentHasPublishedCourseAccess() {
        for (User.Role role : User.Role.values()) {
            String email = switch (role) {
                case STUDENT -> E2eTestCredentials.STUDENT;
                case CURATOR -> E2eTestCredentials.CURATOR;
                case ADMIN -> E2eTestCredentials.ADMIN;
            };
            User user = users.findByEmail(email).orElseThrow();
            assertThat(user.getRole()).isEqualTo(role);
            assertThat(user.getIsEmailVerified()).isTrue();
            assertThat(user.getIsActive()).isTrue();
            loginAs(email, E2eTestCredentials.PASSWORD);
            assertThat(page.url()).isEqualTo(url("/"));
            context.clearCookies();
        }

        User student = users.findByEmail(E2eTestCredentials.STUDENT).orElseThrow();
        var course = courses.findAll().stream()
                .filter(c -> E2eTestCredentials.COURSE_TITLE.equals(c.getTitle()))
                .findFirst().orElseThrow();
        assertThat(course.getIsPublished()).isTrue();
        Enrollment enrollment = enrollments.findByUserIdAndCourseId(student.getId(), course.getId()).orElseThrow();
        assertThat(enrollment.getStatus()).isEqualTo(Enrollment.Status.ACTIVE);
        assertThat(enrollment.getAccessEndDate()).isAfter(LocalDateTime.now());
    }
}
