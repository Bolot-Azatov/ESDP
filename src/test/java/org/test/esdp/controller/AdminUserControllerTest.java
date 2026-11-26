package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.UserAdminView;
import org.test.esdp.exception.SelfBlockException;
import org.test.esdp.exception.SelfRoleChangeException;
import org.test.esdp.model.User;
import org.test.esdp.service.AdminUserService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminUserController.class)
class AdminUserControllerTest extends ControllerTestBase {

    @MockitoBean
    private AdminUserService adminUserService;

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentGets403() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/users/2/role").with(csrf()).param("role", "ADMIN"))
                .andExpect(status().isForbidden());

        verify(adminUserService, never()).changeRole(anyLong(), any(), anyString());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void usersAreSearchedByTextAndRole() throws Exception {
        UserAdminView row = mock(UserAdminView.class);
        Page<UserAdminView> page = new PageImpl<>(List.of(row));
        when(adminUserService.findUsers(" айбек ", User.Role.STUDENT, 1, 20)).thenReturn(page);

        mockMvc.perform(get("/admin/users").param("q", " айбек ").param("role", "STUDENT").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("users", List.of(row)))
                .andExpect(model().attribute("q", "айбек"))
                .andExpect(model().attribute("selectedRole", User.Role.STUDENT))
                .andExpect(model().attribute("roles", User.Role.values()));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void usersWithoutFilter() throws Exception {
        when(adminUserService.findUsers(null, null, 0, 20)).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("q", ""));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void roleIsChanged() throws Exception {
        mockMvc.perform(post("/admin/users/2/role").with(csrf()).param("role", "CURATOR"))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("userRoleUpdated"));

        verify(adminUserService).changeRole(2L, User.Role.CURATOR, ADMIN);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void adminCannotChangeOwnRole() throws Exception {
        doThrow(new SelfRoleChangeException("self")).when(adminUserService).changeRole(1L, User.Role.STUDENT, ADMIN);

        mockMvc.perform(post("/admin/users/1/role").with(csrf()).param("role", "STUDENT"))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("userRoleError"))
                .andExpect(flash().attributeCount(1));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void userIsBlockedOrUnblocked() throws Exception {
        mockMvc.perform(post("/admin/users/2/toggle-active").with(csrf()))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("userStatusUpdated"));

        verify(adminUserService).toggleActive(2L, ADMIN);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void adminCannotBlockHimself() throws Exception {
        doThrow(new SelfBlockException("self")).when(adminUserService).toggleActive(1L, ADMIN);

        mockMvc.perform(post("/admin/users/1/toggle-active").with(csrf()))
                .andExpect(flash().attributeExists("userRoleError"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void changeRoleWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/admin/users/2/role").param("role", "CURATOR"))
                .andExpect(status().isForbidden());
    }
}
