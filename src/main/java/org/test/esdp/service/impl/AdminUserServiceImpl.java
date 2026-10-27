package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.UserAdminView;
import org.test.esdp.exception.SelfBlockException;
import org.test.esdp.exception.SelfRoleChangeException;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.AdminUserService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final SessionRegistry sessionRegistry;

    @Override
    @Transactional(readOnly = true)
    public List<UserAdminView> findUsers(String q, User.Role role) {
        List<User> users;

        if (q != null && !q.isBlank()) {
            users = userRepository.findByEmailContainingIgnoreCaseOrderByCreatedAtDesc(q.trim());
        } else if (role != null) {
            users = userRepository.findByRoleOrderByCreatedAtDesc(role);
        } else {
            users = userRepository.findAllByOrderByCreatedAtDesc();
        }

        return users.stream()
                .map(UserAdminView::from)
                .toList();
    }

    @Override
    @Transactional
    public void changeRole(Long userId, User.Role role, String adminEmail) {

        User user = userRepository.findById(userId).orElseThrow(
                () -> {
                    log.info("Пользователь с id-{} не найден", userId);
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
                }
        );

        if(user.getEmail().equalsIgnoreCase(adminEmail)) {

            log.warn("Администратор {} попытался изменить роль самому себе", adminEmail);
            throw new SelfRoleChangeException("Вы не можете изменить роль самому себе");
        }

        user.setRole(role);
        userRepository.save(user);
        log.info("Администратор {} изменил роль пользователя {} на {}", adminEmail, user.getEmail(), role);

        expireUserSessions(user.getEmail());
    }

    @Override
    public void toggleActive(Long userId, String adminEmail) {

        User user = userRepository.findById(userId).orElseThrow(
                () -> {
                    log.info("Пользователь с id-{} не найден", userId);
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
                }
        );

        if(user.getEmail().equalsIgnoreCase(adminEmail)) {

            log.warn("Администратор {} попытался заблокировать сам себя", adminEmail);
            throw new SelfBlockException("Вы не можете заблокировать самого себя");
        }

        boolean currentStatus = Boolean.TRUE.equals(user.getIsActive());
        user.setIsActive(!currentStatus);
        userRepository.save(user);
        log.info("Администратор {} изменил статус активности пользователя {} на {}", adminEmail, user.getEmail(), !currentStatus);

        if (!user.getIsActive()) {
            expireUserSessions(user.getEmail());
        }

    }

    private void expireUserSessions(String email) {
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal instanceof UserDetails userDetails) {
                if (userDetails.getUsername().equalsIgnoreCase(email)) {
                    List<SessionInformation> sessions = sessionRegistry.getAllSessions(principal, false);
                    for (SessionInformation session : sessions) {
                        log.info("Инвалидация сессии ID={} для пользователя {}", session.getSessionId(), email);
                        session.expireNow();
                    }
                }
            }
        }
    }
}