package org.test.esdp.e2e;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RoleMenuE2eTest extends E2eTestBase {

    private static final String PASSWORD = E2eTestCredentials.PASSWORD;
    private static final String STUDENT = E2eTestCredentials.STUDENT;
    private static final String CURATOR = E2eTestCredentials.CURATOR;
    private static final String ADMIN = E2eTestCredentials.ADMIN;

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
                "Заказы", "Заявки на возврат", "Выручка", "Обращения", "Корпоративные заявки", "Корпоративные клиенты",
                "Страницы сайта", "Кабинет куратора", "Уведомления в Telegram", "На сайт");
    }

    private List<String> menuItems() {
        List<String> items = new ArrayList<>();
        for (String text : page.locator("nav.cab-nav a").allInnerTexts()) {
            items.add(text.replaceAll("\\s*\\d+$", "").trim());
        }
        return items;
    }

}
