package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.UserAdminView;
import org.test.esdp.model.User;

public interface AdminUserService {

    Page<UserAdminView> findUsers(String q, User.Role role, int page, int size);

    void changeRole(Long userId, User.Role role, String adminEmail);

    void toggleActive(Long userId, String adminEmail);

}