package org.test.esdp.e2e;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AccessE2eTest extends E2eTestBase {

    private static final String PASSWORD = "e2e-pass-123";
    private static final String STUDENT = "e2e-student@test.local";
    private static final String CURATOR = "e2e-curator@test.local";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void createUsers() {
        createIfMissing(STUDENT, User.Role.STUDENT);
        createIfMissing(CURATOR, User.Role.CURATOR);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/admin", "/curator"})
    void studentIsDeniedForeignZone(String path) {
        loginAs(STUDENT, PASSWORD);

        assertAccessDenied(path);
    }

    @Test
    void curatorIsDeniedAdminZone() {
        loginAs(CURATOR, PASSWORD);

        assertAccessDenied("/admin");
    }

    @Test
    void guestOpeningCabinetGetsLoginPage() {
        open("/cabinet");

        assertThat(page).hasURL(url("/login"));
        assertThat(page.locator("form.auth-form input[name=email]")).isVisible();
        assertThat(page.locator("form.auth-form input[name=password]")).isVisible();
    }

    private void assertAccessDenied(String path) {
        Response response = page.navigate(url(path));

        assertEquals(403, response.status());
        assertThat(page).hasURL(url(path));
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Доступ запрещён")))
                .isVisible();
        assertThat(page.locator("nav.cab-nav")).hasCount(0);
    }

    private void createIfMissing(String email, User.Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        userRepository.save(User.builder()
                .firstName("E2E")
                .lastName(role.name())
                .email(email)
                .password(passwordEncoder.encode(PASSWORD))
                .role(role)
                .isEmailVerified(true)
                .build());
    }
}
