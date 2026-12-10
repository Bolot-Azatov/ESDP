package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(OutputCaptureExtension.class)
class CaptchaServiceImplTest {

    private MockRestServiceServer server;

    @Test
    void disabledCaptchaRejectsNothing() {
        CaptchaServiceImpl captcha = create(false);

        assertFalse(captcha.isEnabled());
        assertNull(captcha.getSiteKey());
        assertFalse(captcha.rejects(new MockHttpServletRequest()));
    }

    @Test
    void disabledWithoutKeysStartsNormally() {
        CaptchaServiceImpl captcha = new CaptchaServiceImpl(RestClient.builder(), false, "", "", "");

        assertFalse(captcha.isEnabled());
        assertFalse(captcha.rejects(new MockHttpServletRequest()));
    }

    @Test
    void enabledWithoutSiteKeyFailsFast() {
        assertThrows(IllegalStateException.class,
                () -> new CaptchaServiceImpl(RestClient.builder(), true, " ", "secret", ""));
    }

    @Test
    void enabledWithoutSecretKeyFailsFast() {
        assertThrows(IllegalStateException.class,
                () -> new CaptchaServiceImpl(RestClient.builder(), true, "site", "", ""));
    }

    @Test
    void emptyTokenIsRejectedWithoutCallingCloudflare() {
        CaptchaServiceImpl captcha = create(true);

        assertEquals("site", captcha.getSiteKey());
        assertTrue(captcha.rejects(new MockHttpServletRequest()));
        server.verify();
    }

    @Test
    void validTokenPasses() {
        CaptchaServiceImpl captcha = create(true);
        server.expect(requestTo(CaptchaServiceImpl.VERIFY_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().formDataContains(java.util.Map.of("secret", "secret", "response", "token-1")))
                .andRespond(withSuccess("{\"success\":true}", MediaType.APPLICATION_JSON));

        assertFalse(captcha.rejects(request("token-1")));
        server.verify();
    }

    @Test
    void validTokenWithMatchingHostnamePasses() {
        CaptchaServiceImpl captcha = create(true, "brainecology.kg");
        server.expect(requestTo(CaptchaServiceImpl.VERIFY_URL))
                .andRespond(withSuccess("{\"success\":true,\"hostname\":\"BrainEcology.KG\"}",
                        MediaType.APPLICATION_JSON));

        assertFalse(captcha.rejects(request("token-1")));
        server.verify();
    }

    @Test
    void validTokenWithOneOfAllowedHostnamesPasses() {
        CaptchaServiceImpl captcha = create(true, "brainecology.kg, www.brainecology.kg");
        server.expect(requestTo(CaptchaServiceImpl.VERIFY_URL))
                .andRespond(withSuccess("{\"success\":true,\"hostname\":\"www.brainecology.kg\"}",
                        MediaType.APPLICATION_JSON));

        assertFalse(captcha.rejects(request("token-1")));
        server.verify();
    }

    @Test
    void tokenWithForeignHostnameIsRejected(CapturedOutput output) {
        CaptchaServiceImpl captcha = create(true, "brainecology.kg");
        server.expect(requestTo(CaptchaServiceImpl.VERIFY_URL))
                .andRespond(withSuccess("{\"success\":true,\"hostname\":\"evil.example\"}",
                        MediaType.APPLICATION_JSON));

        assertTrue(captcha.rejects(request("token-1")));
        assertTrue(output.getOut().contains("evil.example"));
        server.verify();
    }

    @Test
    void tokenWithoutHostnameIsRejectedWhenHostnameConfigured() {
        CaptchaServiceImpl captcha = create(true, "brainecology.kg");
        server.expect(requestTo(CaptchaServiceImpl.VERIFY_URL))
                .andRespond(withSuccess("{\"success\":true}", MediaType.APPLICATION_JSON));

        assertTrue(captcha.rejects(request("token-1")));
        server.verify();
    }

    @Test
    void invalidTokenIsRejectedAndLogsErrorCodes(CapturedOutput output) {
        CaptchaServiceImpl captcha = create(true);
        server.expect(requestTo(CaptchaServiceImpl.VERIFY_URL))
                .andRespond(withSuccess(
                        "{\"success\":false,\"error-codes\":[\"invalid-input-response\",\"timeout-or-duplicate\"]}",
                        MediaType.APPLICATION_JSON));

        assertTrue(captcha.rejects(request("bad")));
        assertTrue(output.getOut().contains("invalid-input-response"));
        assertTrue(output.getOut().contains("timeout-or-duplicate"));
    }

    @Test
    void cloudflareErrorIsRejected() {
        CaptchaServiceImpl captcha = create(true);
        server.expect(requestTo(CaptchaServiceImpl.VERIFY_URL)).andRespond(withServerError());

        assertTrue(captcha.rejects(request("token-1")));
    }

    private MockHttpServletRequest request(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/contacts");
        request.addParameter("cf-turnstile-response", token);
        request.setRemoteAddr("10.0.0.1");
        return request;
    }

    private CaptchaServiceImpl create(boolean enabled) {
        return create(enabled, "");
    }

    private CaptchaServiceImpl create(boolean enabled, String expectedHostname) {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        return new CaptchaServiceImpl(builder, enabled, "site", "secret", expectedHostname);
    }
}