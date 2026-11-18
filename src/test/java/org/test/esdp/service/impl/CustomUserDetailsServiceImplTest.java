
package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsServiceImpl userDetailsService;

    @Test
    void blockedUserShouldBeDisabled() {
        User user = createUser(false);

        when(userRepository.findByEmail("student@brain.test"))
                .thenReturn(Optional.of(user));

        UserDetails details = userDetailsService
                .loadUserByUsername("student@brain.test");

        assertFalse(details.isEnabled());
        assertEquals("student@brain.test", details.getUsername());

        verify(userRepository).findByEmail("student@brain.test");
    }

    @Test
    void activeUserShouldBeEnabled() {
        User user = createUser(true);

        when(userRepository.findByEmail("student@brain.test"))
                .thenReturn(Optional.of(user));

        UserDetails details = userDetailsService
                .loadUserByUsername("student@brain.test");

        assertTrue(details.isEnabled());
        assertEquals("student@brain.test", details.getUsername());

        verify(userRepository).findByEmail("student@brain.test");
    }

    @Test
    void unknownEmailShouldThrowException() {
        when(userRepository.findByEmail("unknown@brain.test"))
                .thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService
                        .loadUserByUsername("unknown@brain.test")
        );

        assertEquals(
                "Пользователь не найден: unknown@brain.test",
                exception.getMessage()
        );

        verify(userRepository).findByEmail("unknown@brain.test");
    }

    @Test
    void emailShouldBeTrimmedAndLowercased() {
        User user = createUser(true);

        when(userRepository.findByEmail("student@brain.test"))
                .thenReturn(Optional.of(user));

        UserDetails details = userDetailsService
                .loadUserByUsername("  STUDENT@BRAIN.TEST  ");

        assertEquals("student@brain.test", details.getUsername());
        assertTrue(details.isEnabled());

        verify(userRepository).findByEmail("student@brain.test");
    }

    @Test
    void nullActiveStatusShouldBeDisabled() {
        User user = createUser(null);

        when(userRepository.findByEmail("student@brain.test"))
                .thenReturn(Optional.of(user));

        UserDetails details = userDetailsService
                .loadUserByUsername("student@brain.test");

        assertFalse(details.isEnabled());

        verify(userRepository).findByEmail("student@brain.test");
    }

    @Test
    void userShouldHaveCorrectRole() {
        User user = createUser(true);
        user.setRole(User.Role.STUDENT);

        when(userRepository.findByEmail("student@brain.test"))
                .thenReturn(Optional.of(user));

        UserDetails details = userDetailsService
                .loadUserByUsername("student@brain.test");

        assertTrue(
                details.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_STUDENT"))
        );

        verify(userRepository).findByEmail("student@brain.test");
    }

    @Test
    void userDetailsShouldContainEncodedPassword() {
        User user = createUser(true);

        when(userRepository.findByEmail("student@brain.test"))
                .thenReturn(Optional.of(user));

        UserDetails details = userDetailsService
                .loadUserByUsername("student@brain.test");

        assertEquals("encoded-password", details.getPassword());

        verify(userRepository).findByEmail("student@brain.test");
    }

    private User createUser(Boolean active) {
        return User.builder()
                .email("student@brain.test")
                .password("encoded-password")
                .firstName("Test")
                .lastName("Student")
                .role(User.Role.STUDENT)
                .isActive(active)
                .build();
    }
}
