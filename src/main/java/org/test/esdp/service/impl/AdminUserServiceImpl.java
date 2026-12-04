package org.test.esdp.service.impl;

import org.test.esdp.util.LogMasks;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final SessionRegistry sessionRegistry;

    @Override
    @Transactional(readOnly = true)
    public Page<UserAdminView> findUsers(String q, User.Role role, int page, int size) {
        if (page < 0) {
            page = 0;
        }

        Page<User> users = loadUsers(q, role, page, size);

        if (users.getTotalPages() > 0 && page >= users.getTotalPages()) {
            page = users.getTotalPages() - 1;
            users = loadUsers(q, role, page, size);
        }

        List<UserAdminView> views = new ArrayList<>();
        for (User user : users.getContent()) {
            views.add(UserAdminView.from(user));
        }

        return new PageImpl<>(views, users.getPageable(), users.getTotalElements());
    }

    private Page<User> loadUsers(String q, User.Role role, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        boolean hasQuery = q != null && !q.isBlank();

        if (hasQuery && role != null) {
            return userRepository.findByEmailContainingIgnoreCaseAndRole(q.trim(), role, pageable);
        }

        if (hasQuery) {
            return userRepository.findByEmailContainingIgnoreCase(q.trim(), pageable);
        }

        if (role != null) {
            return userRepository.findByRole(role, pageable);
        }

        return userRepository.findAll(pageable);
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

            log.warn("Администратор {} попытался изменить роль самому себе", LogMasks.maskEmail(adminEmail));
            throw new SelfRoleChangeException("Вы не можете изменить роль самому себе");
        }

        user.setRole(role);
        userRepository.save(user);
        log.info("Администратор {} изменил роль пользователя id={} на {}", LogMasks.maskEmail(adminEmail), user.getId(), role);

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

            log.warn("Администратор {} попытался заблокировать сам себя", LogMasks.maskEmail(adminEmail));
            throw new SelfBlockException("Вы не можете заблокировать самого себя");
        }

        boolean currentStatus = Boolean.TRUE.equals(user.getIsActive());
        user.setIsActive(!currentStatus);
        userRepository.save(user);
        log.info("Администратор {} изменил статус активности пользователя id={} на {}", LogMasks.maskEmail(adminEmail), user.getId(), !currentStatus);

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
                        log.info("Инвалидация сессии пользователя {}", LogMasks.maskEmail(email));
                        session.expireNow();
                    }
                }
            }
        }
    }
}