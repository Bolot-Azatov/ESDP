package org.test.esdp.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.test.esdp.service.impl.RateLimitServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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
            assertEquals(200, attempt("student@test.local", "127.0.0.1"));
        }
    }

    @Test
    void sixthAttemptIsBlocked() throws Exception {

        for (int i = 0; i < 5; i++) {
            attempt("student@test.local", "127.0.0.1");
        }

        MockHttpServletRequest request =
                loginRequest("student@test.local", "127.0.0.1");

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
    void successfulLoginResetsAttempts() throws Exception {

        for (int i = 0; i < 4; i++) {
            attempt("student@test.local", "127.0.0.1");
        }

        filter.recordSuccess(
                loginRequest("student@test.local", "127.0.0.1")
        );

        for (int i = 0; i < 5; i++) {
            assertEquals(200, attempt("student@test.local", "127.0.0.1"));
        }
    }

    @Test
    void emailIsNormalized() throws Exception {

        for (int i = 0; i < 5; i++) {
            attempt("Student@Test.Local", "127.0.0.1");
        }

        assertEquals(429, attempt("student@test.local", "127.0.0.1"));
    }

    @Test
    void ipLimitBlocksTwentyFirstAttempt() throws Exception {

        for (int i = 0; i < 20; i++) {
            attempt("student" + i + "@test.local", "127.0.0.1");
        }

        assertEquals(429, attempt("another@test.local", "127.0.0.1"));
    }

    @Test
    void attackerFromOtherIpDoesNotBlockOwner() throws Exception {

        for (int i = 0; i < 10; i++) {
            attempt("student@test.local", "10.0.0.5");
        }

        assertEquals(200, attempt("student@test.local", "127.0.0.1"));
    }

    @Test
    void forwardedForHeaderDoesNotResetCounter() throws Exception {

        for (int i = 0; i < 5; i++) {
            MockHttpServletRequest request =
                    loginRequest("student@test.local", "127.0.0.1");
            request.addHeader("X-Forwarded-For", "1.2.3." + i);
            filter.doFilter(request, new MockHttpServletResponse(), mock(FilterChain.class));
        }

        MockHttpServletRequest request =
                loginRequest("student@test.local", "127.0.0.1");
        request.addHeader("X-Forwarded-For", "1.2.3.4");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, mock(FilterChain.class));

        assertEquals(429, response.getStatus());
    }

    @Test
    void parallelAttemptsDoNotBypassLimit() throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(10);

        try {
            List<Callable<Integer>> tasks = new ArrayList<>();

            for (int i = 0; i < 30; i++) {
                tasks.add(new Callable<Integer>() {
                    @Override
                    public Integer call() throws Exception {
                        return attempt("student@test.local", "127.0.0.1");
                    }
                });
            }

            int passed = 0;

            for (Future<Integer> future : executor.invokeAll(tasks)) {
                if (future.get() == 200) {
                    passed++;
                }
            }

            assertEquals(5, passed);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void disabledFilterNeverBlocks() throws Exception {

        filter = new LoginRateLimitFilter(new RateLimitServiceImpl(), false);

        for (int i = 0; i < 30; i++) {
            assertEquals(200, attempt("student@test.local", "127.0.0.1"));
        }
    }

    private int attempt(String email, String ip) throws Exception {

        MockHttpServletRequest request = loginRequest(email, ip);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, mock(FilterChain.class));

        return response.getStatus();
    }

    private MockHttpServletRequest loginRequest(String email, String ip) {

        MockHttpServletRequest request =
                new MockHttpServletRequest("POST", "/login");

        request.setServletPath("/login");
        request.setRemoteAddr(ip);
        request.addParameter("email", email);

        return request;
    }
}
