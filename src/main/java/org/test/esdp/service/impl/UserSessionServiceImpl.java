package org.test.esdp.service.impl;

import org.test.esdp.util.LogMasks;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.test.esdp.model.User;
import org.test.esdp.service.UserSessionService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSessionServiceImpl implements UserSessionService {

    private final SessionRegistry sessionRegistry;

    @Override
    public void expireAllSessions(User user) {
        expireOtherSessions(user, null);
    }

    @Override
    public void expireOtherSessions(User user, String currentSessionId) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }
        String email = user.getEmail();
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal instanceof UserDetails userDetails
                    && userDetails.getUsername().equalsIgnoreCase(email)) {
                List<SessionInformation> sessions = sessionRegistry.getAllSessions(principal, false);
                for (SessionInformation session : sessions) {
                    if (currentSessionId != null && currentSessionId.equals(session.getSessionId())) {
                        continue;
                    }
                    log.info("Инвалидация сессии для пользователя {}", LogMasks.maskEmail(email));
                    session.expireNow();
                }
            }
        }
    }
}