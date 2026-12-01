package org.test.esdp.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.test.esdp.service.impl.RateLimitServiceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoginRateLimitFilterTest {

    private LoginRateLimitFilter filter;

    @BeforeEach
    void setUp() {
        filter = new LoginRateLimitFilter(
                new RateLimitServiceImpl()
        );
    }

    @Test
    void firstFiveAttemptsAreAllowed() throws Exception {

        for (int i = 0; i < 5; i++) {

            MockHttpServletRequest request =
                    loginRequest("student@test.local");

            MockHttpServletResponse response =
                    new MockHttpServletResponse();

            FilterChain chain = mock(FilterChain.class);

            filter.doFilter(request, response, chain);

            verify(chain).doFilter(request, response);

            filter.recordFailure(request);
        }
    }

    @Test
    void sixthFailedAttemptIsBlocked() throws Exception {

        for (int i = 0; i < 5; i++) {
            filter.recordFailure(
                    loginRequest("student@test.local")
            );
        }

        MockHttpServletRequest request =
                loginRequest("student@test.local");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(429, response.getStatus());

        assertEquals(
                "/login-rate-limited",
                response.getForwardedUrl()
        );

        assertNotNull(response.getHeader("Retry-After"));

        assertNotNull(
                request.getAttribute("rateLimitMinutes")
        );

        verifyNoInteractions(chain);
    }

    @Test
    void successfulLoginResetsEmailAttempts() throws Exception {

        for (int i = 0; i < 4; i++) {
            filter.recordFailure(
                    loginRequest("student@test.local")
            );
        }

        filter.recordSuccess(
                loginRequest("student@test.local")
        );

        filter.recordFailure(
                loginRequest("student@test.local")
        );

        MockHttpServletRequest request =
                loginRequest("student@test.local");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void emailIsNormalized() throws Exception {

        for (int i = 0; i < 5; i++) {
            filter.recordFailure(
                    loginRequest("Student@Test.Local")
            );
        }

        MockHttpServletRequest request =
                loginRequest("student@test.local");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(429, response.getStatus());

        verifyNoInteractions(chain);
    }

    @Test
    void ipLimitBlocksTwentyFirstAttempt() throws Exception {

        for (int i = 0; i < 20; i++) {
            filter.recordFailure(
                    loginRequest("student" + i + "@test.local")
            );
        }

        MockHttpServletRequest request =
                loginRequest("another@test.local");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(429, response.getStatus());

        verifyNoInteractions(chain);
    }

    @Test
    void anotherEmailIsNotBlockedByEmailLimit() throws Exception {

        for (int i = 0; i < 5; i++) {
            filter.recordFailure(
                    loginRequest("student@test.local")
            );
        }

        MockHttpServletRequest request =
                loginRequest("another@test.local");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    private MockHttpServletRequest loginRequest(String email) {

        MockHttpServletRequest request =
                new MockHttpServletRequest("POST", "/login");

        request.setServletPath("/login");
        request.setRemoteAddr("127.0.0.1");
        request.addParameter("email", email);

        return request;
    }
}
