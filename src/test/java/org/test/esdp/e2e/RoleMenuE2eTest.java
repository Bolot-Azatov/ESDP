package org.test.esdp.e2e;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RoleMenuE2eTest extends E2eTestBase {

    private static final String PASSWORD = "e2e-pass-123";
    private static final String STUDENT = "e2e-student@test.local";
    private static final String CURATOR = "e2e-curator@test.local";
    private static final String ADMIN = "e2e-admin@test.local";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void createUsers() {
        createIfMissing(STUDENT, User.Role.STUDENT);
        createIfMissing(CURATOR, User.Role.CURATOR);
        createIfMissing(ADMIN, User.Role.ADMIN);
    }

    @Test
    void studentSeesCabinetMenuOnly() {
        loginAs(STUDENT, PASSWORD);
        open("/cabinet");

        List<String> menu = menuItems();

        assertThat(menu).containsExactly(
                "Главная", "Мои курсы", "Мой прогресс", "Мои практики", "Материалы", "Сертификаты",
                "Мои нейроритуалы", "Моё состояние", "Нейротренировки", "Сообщения", "Мои покупки", "Профиль");
        assertThat(menu).doesNotContain(
                "Обзор", "Курсы", "Пользователи", "Доступы", "Заказы", "Страницы сайта", "Мои ученики");
        assertThat(page.locator("a[href='/admin']").count()).isZero();
    }

    @Test
    void curatorSeesCuratorMenu() {
        loginAs(CURATOR, PASSWORD);
        open("/curator");

        assertThat(menuItems()).containsExactly(
                "Обзор", "Мои ученики", "Задания", "Вопросы", "Уведомления в Telegram", "На сайт");
    }

    @Test
    void adminSeesAdminMenu() {
        loginAs(ADMIN, PASSWORD);
        open("/admin");

        assertThat(menuItems()).containsExactly(
                "Обзор", "Курсы", "Продукты", "Статьи", "Пользователи", "Доступы",
                "Заказы", "Выручка", "Обращения", "Корпоративные заявки", "Корпоративные клиенты",
                "Страницы сайта", "Кабинет куратора", "Уведомления в Telegram", "На сайт");
    }

    private List<String> menuItems() {
        List<String> items = new ArrayList<>();
        for (String text : page.locator("nav.cab-nav a").allInnerTexts()) {
            items.add(text.replaceAll("\\s*\\d+$", "").trim());
        }
        return items;
    }

    private void createIfMissing(String email, User.Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        userRepository.save(User.builder()
                .firstName("E2E")
                .lastName(role.name())
                .email(email)
                .password(passwordEncoder.encode(PASSWORD))
                .role(role)
                .isEmailVerified(true)
                .build());
    }
}
