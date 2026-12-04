package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.test.esdp.model.User;

import java.util.List;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserSessionServiceImplTest {

    @Mock
    private SessionRegistry sessionRegistry;

    @InjectMocks
    private UserSessionServiceImpl userSessionService;

    @Test
    void expireAllSessionsExpiresEverySessionIgnoringEmailCaseAndLeavesOthersUntouched() {
        User target = user("student@brain.test");
        UserDetails matchingPrincipal = principal("STUDENT@BRAIN.TEST");
        UserDetails otherPrincipal = principal("other@brain.test");

        SessionInformation first = session("s-1");
        SessionInformation second = session("s-2");

        when(sessionRegistry.getAllPrincipals()).thenReturn(List.of(matchingPrincipal, otherPrincipal));
        when(sessionRegistry.getAllSessions(matchingPrincipal, false)).thenReturn(List.of(first, second));

        userSessionService.expireAllSessions(target);

        verify(first).expireNow();
        verify(second).expireNow();
        verify(sessionRegistry, never()).getAllSessions(otherPrincipal, false);
    }

    @Test
    void expireOtherSessionsKeepsCurrentSessionAndExpiresOthers() {
        User target = user("student@brain.test");
        UserDetails matchingPrincipal = principal("student@brain.test");

        SessionInformation current = session("current-session");
        SessionInformation attacker = session("other-session");

        when(sessionRegistry.getAllPrincipals()).thenReturn(List.of(matchingPrincipal));
        when(sessionRegistry.getAllSessions(matchingPrincipal, false)).thenReturn(List.of(current, attacker));

        userSessionService.expireOtherSessions(target, "current-session");

        verify(current, never()).expireNow();
        verify(attacker).expireNow();
    }

    @Test
    void nullUserOrBlankEmailDoesNothing() {
        userSessionService.expireAllSessions(null);
        userSessionService.expireAllSessions(user(null));
        userSessionService.expireAllSessions(user("   "));
        userSessionService.expireOtherSessions(null, "s-1");
        userSessionService.expireOtherSessions(user(null), "s-1");

        verifyNoInteractions(sessionRegistry);
    }

    private User user(String email) {
        User user = new User();
        user.setEmail(email);
        return user;
    }

    private UserDetails principal(String email) {
        return org.springframework.security.core.userdetails.User.withUsername(email)
                .password("password")
                .roles("STUDENT")
                .build();
    }

    private SessionInformation session(String id) {
        SessionInformation info = mock(SessionInformation.class);
        lenient().when(info.getSessionId()).thenReturn(id);
        return info;
    }
}