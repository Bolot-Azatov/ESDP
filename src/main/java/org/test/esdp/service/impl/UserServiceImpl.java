package org.test.esdp.service.impl;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.test.esdp.dto.ChangePasswordForm;
import org.test.esdp.dto.ProfileForm;
import org.test.esdp.dto.RegisterForm;
import org.test.esdp.exception.EmailAlreadyExistsException;
import org.test.esdp.exception.PasswordMismatchException;
import org.test.esdp.exception.WrongPasswordException;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.EmailVerificationService;
import org.test.esdp.service.UserService;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;

    @Override
    @Transactional
    public User register(RegisterForm registerForm) {
        if(!registerForm.getPassword().equals(registerForm.getConfirmPassword())){
            throw new PasswordMismatchException("Введенные пароли не совпадают, повторите попытку");
        }

        String email = registerForm.getEmail().trim().toLowerCase();
        if(userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Пользователь с такой почтой уже существует");
        }

        User savedUser = new User();

        try {
            savedUser = userRepository.save(fromDtoToEntity(registerForm, email));
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyExistsException("Пользователь с такой почтой уже существует");
        }

        emailVerificationService.sendVerification(savedUser);
        return savedUser;
    }

    @Override
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + email));
    }

    @Transactional
    @Override
    public void updateProfile(String email, ProfileForm form) {

        User user = getByEmail(email);

        user.setFirstName(form.getName().trim());
        user.setLastName(form.getLastName().trim());

        String phone = form.getPhone();

        if (phone != null) {
            phone = phone.trim();
        }

        user.setPhone(phone == null || phone.isEmpty() ? null : phone);
    }


    @Transactional
    @Override
    public void changePassword(String email, ChangePasswordForm form) {

        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new PasswordMismatchException("Пароли не совпадают");
        }

        User user = getByEmail(email);

        if (!passwordEncoder.matches(form.getOldPassword(), user.getPassword())) {
            throw new WrongPasswordException();
        }

        user.setPassword(passwordEncoder.encode(form.getNewPassword()));
    }

    @Transactional
    @Override
    public void updateLanguage(String email, String language) {
        ContentLanguage.of(language).ifPresent(contentLanguage ->
                userRepository.findByEmail(email).ifPresent(user -> {
                    user.setLanguage(contentLanguage.getCode());
                    userRepository.save(user);
                }));
    }


    private String cleanPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim();
    }

    private User fromDtoToEntity(RegisterForm registerForm, String email) {
        return User.builder()
                .email(email)
                .password(passwordEncoder.encode(registerForm.getPassword()))
                .firstName(registerForm.getName().trim())
                .lastName(registerForm.getLastName().trim())
                .phone(cleanPhone(registerForm.getPhone()))
                .role(User.Role.STUDENT)
                .language(ContentLanguage.from(LocaleContextHolder.getLocale()).getCode())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findCurators() {
        return userRepository.findByRoleOrderByCreatedAtDesc(
                User.Role.CURATOR
        );
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден")
                );
    }


}
