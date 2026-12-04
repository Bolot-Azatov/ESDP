package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.exception.SelfBlockException;
import org.test.esdp.exception.SelfRoleChangeException;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.UserSessionService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserSessionService userSessionService;

    @InjectMocks
    private AdminUserServiceImpl adminUserService;

    @Test
    void adminCannotChangeOwnRole() {
        User admin = user(1L, "admin@brain.test", User.Role.ADMIN, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(SelfRoleChangeException.class,
                () -> adminUserService.changeRole(1L, User.Role.STUDENT, "admin@brain.test"));

        assertEquals(User.Role.ADMIN, admin.getRole());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userSessionService);
    }

    @Test
    void adminCannotChangeOwnRoleWithDifferentEmailCase() {
        User admin = user(1L, "admin@brain.test", User.Role.ADMIN, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(SelfRoleChangeException.class,
                () -> adminUserService.changeRole(1L, User.Role.CURATOR, "ADMIN@BRAIN.TEST"));

        assertEquals(User.Role.ADMIN, admin.getRole());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userSessionService);
    }

    @Test
    void adminCannotBlockSelf() {
        User admin = user(1L, "admin@brain.test", User.Role.ADMIN, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(SelfBlockException.class,
                () -> adminUserService.toggleActive(1L, "admin@brain.test"));

        assertTrue(admin.getIsActive());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userSessionService);
    }

    @Test
    void adminCannotBlockSelfWithDifferentEmailCase() {
        User admin = user(1L, "admin@brain.test", User.Role.ADMIN, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(SelfBlockException.class,
                () -> adminUserService.toggleActive(1L, "ADMIN@BRAIN.TEST"));

        assertTrue(admin.getIsActive());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userSessionService);
    }

    @Test
    void changingOtherUsersRoleSavesAndExpiresAllTheirSessions() {
        User student = user(2L, "student@brain.test", User.Role.STUDENT, true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));

        adminUserService.changeRole(2L, User.Role.CURATOR, "admin@brain.test");

        assertEquals(User.Role.CURATOR, student.getRole());
        verify(userRepository).save(student);
        verify(userSessionService).expireAllSessions(student);
    }

    @Test
    void blockingOtherUserSavesAndExpiresSessions() {
        User student = user(2L, "student@brain.test", User.Role.STUDENT, true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));

        adminUserService.toggleActive(2L, "admin@brain.test");

        assertFalse(student.getIsActive());
        verify(userRepository).save(student);
        verify(userSessionService).expireAllSessions(student);
    }

    @Test
    void unblockingOtherUserSavesWithoutExpiringSessions() {
        User student = user(2L, "student@brain.test", User.Role.STUDENT, false);
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));

        adminUserService.toggleActive(2L, "admin@brain.test");

        assertTrue(student.getIsActive());
        verify(userRepository).save(student);
        verifyNoInteractions(userSessionService);
    }

    @Test
    void changingRoleForMissingUserReturns404() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> adminUserService.changeRole(99L, User.Role.CURATOR, "admin@brain.test"));

        assertEquals(404, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userSessionService);
    }

    @Test
    void togglingMissingUserReturns404() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> adminUserService.toggleActive(99L, "admin@brain.test"));

        assertEquals(404, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userSessionService);
    }

    private User user(Long id, String email, User.Role role, boolean active) {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setRole(role);
        user.setIsActive(active);
        return user;
    }
}