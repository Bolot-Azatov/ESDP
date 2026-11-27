package org.test.esdp.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.test.esdp.dto.ChangePasswordForm;
import org.test.esdp.dto.RegisterForm;
import org.test.esdp.exception.EmailAlreadyExistsException;
import org.test.esdp.exception.PasswordMismatchException;
import org.test.esdp.exception.WrongPasswordException;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.EmailVerificationService;

import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String EMAIL = "student@test.local";

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailVerificationService emailVerificationService;

    @InjectMocks
    private UserServiceImpl userService;

    @AfterEach
    void resetLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void registerWithDifferentPasswordsIsRejected() {
        RegisterForm form = registerForm(EMAIL, "password1", "password2");

        assertThrows(PasswordMismatchException.class, () -> userService.register(form));

        verify(userRepository, never()).save(any());
        verify(emailVerificationService, never()).sendVerification(any());
    }

    @Test
    void registerSavesStudentWithEncodedPasswordAndSendsVerification() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("ky"));
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passwordEncoder.encode("password1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User saved = userService.register(registerForm("  Student@Test.Local ", "password1", "password1"));

        assertEquals(EMAIL, saved.getEmail());
        assertEquals("encoded-password", saved.getPassword());
        assertEquals(User.Role.STUDENT, saved.getRole());
        assertEquals("ky", saved.getLanguage());
        assertEquals("Айгерим", saved.getFirstName());
        assertEquals("Садыкова", saved.getLastName());
        verify(emailVerificationService).sendVerification(saved);
    }

    @Test
    void registerSavesTrimmedPhone() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passwordEncoder.encode("password1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
        RegisterForm form = registerForm(EMAIL, "password1", "password1");
        form.setPhone("  +996 555 123 456 ");

        User saved = userService.register(form);

        assertEquals("+996 555 123 456", saved.getPhone());
    }

    @Test
    void registerWithBlankPhoneSavesNoPhone() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passwordEncoder.encode("password1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
        RegisterForm form = registerForm(EMAIL, "password1", "password1");
        form.setPhone("   ");

        User saved = userService.register(form);

        assertNull(saved.getPhone());
    }

    @Test
    void registerWithUnknownLocaleSavesRussian() {
        LocaleContextHolder.setLocale(Locale.GERMAN);
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passwordEncoder.encode("password1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User saved = userService.register(registerForm(EMAIL, "password1", "password1"));

        assertEquals("ru", saved.getLanguage());
    }

    @Test
    void registerWithTakenEmailIsRejected() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.register(registerForm("STUDENT@test.local", "password1", "password1")));

        verify(userRepository, never()).save(any());
        verify(emailVerificationService, never()).sendVerification(any());
    }

    @Test
    void simultaneousRegistrationWithSameEmailIsRejected() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passwordEncoder.encode("password1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate email"));

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.register(registerForm(EMAIL, "password1", "password1")));

        verify(emailVerificationService, never()).sendVerification(any());
    }

    @Test
    void changePasswordWithWrongOldPasswordKeepsPassword() {
        User user = user();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-old", "old-hash")).thenReturn(false);

        assertThrows(WrongPasswordException.class,
                () -> userService.changePassword(EMAIL, changeForm("wrong-old", "newpass12", "newpass12")));

        assertEquals("old-hash", user.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void changePasswordWithDifferentConfirmationIsRejected() {
        assertThrows(PasswordMismatchException.class,
                () -> userService.changePassword(EMAIL, changeForm("old-pass", "newpass12", "newpass13")));

        verify(userRepository, never()).findByEmail(anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void changePasswordStoresEncodedNewPassword() {
        User user = user();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old-pass", "old-hash")).thenReturn(true);
        when(passwordEncoder.encode("newpass12")).thenReturn("new-hash");

        userService.changePassword(EMAIL, changeForm("old-pass", "newpass12", "newpass12"));

        assertEquals("new-hash", user.getPassword());
    }

    @Test
    void updateLanguageSavesKnownLanguage() {
        User user = user();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        userService.updateLanguage(EMAIL, "EN");

        assertEquals("en", user.getLanguage());
        verify(userRepository).save(user);
    }

    @Test
    void updateLanguageIgnoresUnknownCode() {
        userService.updateLanguage(EMAIL, "de");

        verify(userRepository, never()).findByEmail(anyString());
        verify(userRepository, never()).save(any());
    }

    private RegisterForm registerForm(String email, String password, String confirmPassword) {
        RegisterForm form = new RegisterForm();
        form.setName("  Айгерим ");
        form.setLastName(" Садыкова ");
        form.setEmail(email);
        form.setPassword(password);
        form.setConfirmPassword(confirmPassword);
        form.setAgreement(true);
        return form;
    }

    private ChangePasswordForm changeForm(String oldPassword, String newPassword, String confirmPassword) {
        ChangePasswordForm form = new ChangePasswordForm();
        form.setOldPassword(oldPassword);
        form.setNewPassword(newPassword);
        form.setConfirmPassword(confirmPassword);
        return form;
    }

    private User user() {
        User user = new User();
        user.setId(1L);
        user.setEmail(EMAIL);
        user.setPassword("old-hash");
        user.setLanguage("ru");
        return user;
    }
}
