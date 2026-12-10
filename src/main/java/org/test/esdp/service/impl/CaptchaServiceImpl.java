package org.test.esdp.service.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.test.esdp.service.CaptchaService;

import java.net.URI;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Slf4j
public class CaptchaServiceImpl implements CaptchaService {

    static final String VERIFY_URL = "https://challenges.cloudflare.com/turnstile/v0/siteverify";

    private final RestClient restClient;
    private final boolean enabled;
    private final String siteKey;
    private final String secretKey;
    private final Set<String> allowedHostnames;

    @Autowired
    public CaptchaServiceImpl(
            @Value("${app.captcha.enabled:false}") boolean enabled,
            @Value("${app.captcha.site-key:}") String siteKey,
            @Value("${app.captcha.secret-key:}") String secretKey,
            @Value("${app.captcha.hostname:}") String expectedHostname
    ) {
        this(RestClient.builder().requestFactory(requestFactory()), enabled, siteKey, secretKey, expectedHostname);
    }

    CaptchaServiceImpl(RestClient.Builder builder, boolean enabled, String siteKey, String secretKey) {
        this(builder, enabled, siteKey, secretKey, "");
    }

    CaptchaServiceImpl(
            RestClient.Builder builder,
            boolean enabled,
            String siteKey,
            String secretKey,
            String expectedHostname
    ) {
        this.restClient = builder.build();
        this.siteKey = siteKey == null ? "" : siteKey.trim();
        this.secretKey = secretKey == null ? "" : secretKey.trim();
        this.allowedHostnames = parseHostnames(expectedHostname);

        if (enabled && (this.siteKey.isEmpty() || this.secretKey.isEmpty())) {
            throw new IllegalStateException(
                    "Капча включена (CAPTCHA_ENABLED=true), но не заданы CAPTCHA_SITE_KEY и/или CAPTCHA_SECRET_KEY");
        }
        this.enabled = enabled;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public String getSiteKey() {
        return enabled ? siteKey : null;
    }

    @Override
    public boolean rejects(HttpServletRequest request) {
        if (!enabled) {
            return false;
        }
        return !verify(request.getParameter(TOKEN_PARAM), request.getRemoteAddr());
    }

    boolean verify(String token, String remoteIp) {
        if (token == null || token.isBlank() || token.length() > 2048) {
            return false;
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("secret", secretKey);
        form.add("response", token);
        if (remoteIp != null) {
            form.add("remoteip", remoteIp);
        }

        try {
            VerifyResponse response = restClient.post()
                    .uri(VERIFY_URL)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(VerifyResponse.class);

            if (response == null) {
                log.warn("Капча не пройдена: пустой ответ от Cloudflare Turnstile");
                return false;
            }
            if (!response.success()) {
                List<String> errorCodes = response.errorCodes() != null ? response.errorCodes() : List.of();
                log.warn("Капча не пройдена: error-codes={}", errorCodes);
                return false;
            }
            if (!matchesHostname(response.hostname())) {
                log.warn("Капча отклонена: hostname '{}' не входит в разрешённые {}",
                        response.hostname(), allowedHostnames);
                return false;
            }
            return true;
        } catch (RestClientException e) {
            log.warn("Не удалось проверить капчу: {}", e.getMessage());
            return false;
        }
    }

    private boolean matchesHostname(String actualHostname) {
        if (allowedHostnames.isEmpty()) {
            return true;
        }
        if (actualHostname == null || actualHostname.isBlank()) {
            return false;
        }
        return allowedHostnames.contains(actualHostname.trim().toLowerCase(Locale.ROOT));
    }

    private static Set<String> parseHostnames(String value) {
        if (value == null || value.isBlank()) {
            return Set.of();
        }
        Set<String> hosts = new LinkedHashSet<>();
        for (String part : value.split(",")) {
            String host = normalizeHost(part);
            if (!host.isEmpty()) {
                hosts.add(host);
            }
        }
        return Set.copyOf(hosts);
    }

    private static String normalizeHost(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            try {
                String parsedHost = URI.create(trimmed).getHost();
                return parsedHost == null ? "" : parsedHost.toLowerCase(Locale.ROOT);
            } catch (IllegalArgumentException ignored) {
                return "";
            }
        }
        return trimmed;
    }

    private static SimpleClientHttpRequestFactory requestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return factory;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record VerifyResponse(
            boolean success,
            String hostname,
            @JsonProperty("error-codes") List<String> errorCodes
    ) {
    }
}