package org.test.esdp.service;

import org.test.esdp.dto.UserAdminView;
import org.test.esdp.model.User;

import java.util.List;

public interface AdminUserService {

    List<UserAdminView> findUsers(String q, User.Role role);

    void changeRole(Long userId, User.Role role, String adminEmail);

    void toggleActive(Long userId, String adminEmail);

}