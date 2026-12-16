package org.test.esdp.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.captcha.enabled=false"
)
class ClientIpBehindProxyIntegrationTest {

    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"");
    private static final Pattern SESSION_COOKIE = Pattern.compile("JSESSIONID=([^;]+)");

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    @Value("${local.server.port}")
    private int port;

    @Value("${server.tomcat.remoteip.internal-proxies}")
    private String internalProxies;

    @Test
    void loginLimitOfOneClientDoesNotBlockAnotherBehindProxy() throws Exception {
        LoginPage page = openLoginPage();
        String email = "proxy-" + UUID.randomUUID() + "@test.local";

        for (int i = 0; i < 5; i++) {
            assertEquals(302, login(page, email, "203.0.113.10"));
        }

        assertEquals(429, login(page, email, "203.0.113.10"));
        assertEquals(302, login(page, email, "198.51.100.20"));
    }

    @Test
    void forwardedAddressIsTrustedOnlyFromLocalProxy() {
        Pattern trusted = Pattern.compile(internalProxies);

        assertTrue(trusted.matcher("127.0.0.1").matches());
        assertTrue(trusted.matcher("172.18.0.1").matches());
        assertTrue(trusted.matcher("0:0:0:0:0:0:0:1").matches());

        assertFalse(trusted.matcher("141.101.105.71").matches());
        assertFalse(trusted.matcher("203.0.113.10").matches());
        assertFalse(trusted.matcher("10.0.0.5").matches());
        assertFalse(trusted.matcher("192.168.1.10").matches());
    }

    private LoginPage openLoginPage() throws Exception {
        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder(uri("/login")).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());

        Matcher csrf = CSRF_INPUT.matcher(response.body());
        assertTrue(csrf.find());

        String session = response.headers().allValues("Set-Cookie").stream()
                .map(SESSION_COOKIE::matcher)
                .filter(Matcher::find)
                .map(matcher -> matcher.group(1))
                .findFirst()
                .orElseThrow();

        return new LoginPage(csrf.group(1), session);
    }

    private int login(LoginPage page, String email, String clientIp) throws Exception {
        String form = "email=" + encode(email)
                + "&password=" + encode("wrong-password")
                + "&_csrf=" + encode(page.csrf());

        HttpRequest request = HttpRequest.newBuilder(uri("/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Cookie", "JSESSIONID=" + page.session())
                .header("X-Forwarded-For", clientIp)
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + port + path);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private record LoginPage(String csrf, String session) {
    }
}
