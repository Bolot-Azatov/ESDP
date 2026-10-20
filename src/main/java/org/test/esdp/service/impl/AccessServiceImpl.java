package org.test.esdp.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;

@Service
@Slf4j
public class AccessServiceImpl implements AccessService {

    @Override
    public void checkAccess(User user, Long courseId) {
        // TODO: Реализовать полноценную проверку по Enrollment в тикете 86-87
        log.warn("Временный доступ разрешён для пользователя {} к курсу {}",
                user != null ? user.getEmail() : "anonymous", courseId);
    }
}