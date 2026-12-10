package org.test.esdp.service.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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

import java.time.Duration;

@Service
@Slf4j
public class CaptchaServiceImpl implements CaptchaService {

    static final String VERIFY_URL = "https://challenges.cloudflare.com/turnstile/v0/siteverify";

    private final RestClient restClient;
    private final boolean enabled;
    private final String siteKey;
    private final String secretKey;

    @Autowired
    public CaptchaServiceImpl(
            @Value("${app.captcha.enabled:false}") boolean enabled,
            @Value("${app.captcha.site-key:}") String siteKey,
            @Value("${app.captcha.secret-key:}") String secretKey
    ) {
        this(RestClient.builder().requestFactory(requestFactory()), enabled, siteKey, secretKey);
    }

    CaptchaServiceImpl(RestClient.Builder builder, boolean enabled, String siteKey, String secretKey) {
        this.restClient = builder.build();
        this.siteKey = siteKey == null ? "" : siteKey.trim();
        this.secretKey = secretKey == null ? "" : secretKey.trim();
        this.enabled = enabled && !this.siteKey.isEmpty() && !this.secretKey.isEmpty();
        if (enabled && !this.enabled) {
            log.warn("Капча включена, но ключи CAPTCHA_SITE_KEY / CAPTCHA_SECRET_KEY не заданы — проверка отключена");
        }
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
            return response != null && response.success();
        } catch (RestClientException e) {
            log.warn("Не удалось проверить капчу: {}", e.getMessage());
            return false;
        }
    }

    private static SimpleClientHttpRequestFactory requestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return factory;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record VerifyResponse(boolean success) {
    }
}
