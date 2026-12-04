package org.test.esdp.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@ExtendWith(OutputCaptureExtension.class)
class AuthenticationLogListenerTest {

    @Test
    void badLoginDoesNotLogUserSuppliedLogin(CapturedOutput output) {
        AuthenticationLogListener listener = new AuthenticationLogListener(
                mock(org.test.esdp.service.UserService.class),
                mock(org.springframework.web.servlet.LocaleResolver.class));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.15");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        try {
            listener.onLoginFailure(new AuthenticationFailureBadCredentialsEvent(
                    new UsernamePasswordAuthenticationToken("passwordTypedIntoEmailField", "hidden"),
                    new BadCredentialsException("Bad credentials")));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
        assertTrue(output.getOut().contains("203.0.113.15"));
        assertTrue(output.getOut().contains("BadCredentialsException"));
        assertFalse(output.getOut().contains("passwordTypedIntoEmailField"));
        assertFalse(output.getOut().contains("hidden"));
    }
}
