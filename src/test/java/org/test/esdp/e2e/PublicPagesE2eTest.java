package org.test.esdp.e2e;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PublicPagesE2eTest extends E2eTestBase {

    private static final List<String> KY_GUEST_MENU = List.of(
            "Башкы бет",
            "Курстар",
            "Мектеп жөнүндө",
            "Эксперт",
            "Компаниялар үчүн",
            "Блог",
            "Байланыш"
    );

    private static final List<String> EN_GUEST_MENU = List.of(
            "Home",
            "Courses",
            "About the school",
            "Expert",
            "For companies",
            "Blog",
            "Contacts"
    );

    private static final List<String> RU_GUEST_MENU = List.of(
            "Главная",
            "Курсы",
            "О школе",
            "Эксперт",
            "Для компаний",
            "Блог",
            "Контакты"
    );

    @ParameterizedTest
    @ValueSource(strings = {
            "/",
            "/courses",
            "/about",
            "/expert",
            "/corporate",
            "/contacts",
            "/blog",
            "/products",
            "/legal/offer",
            "/legal/privacy",
            "/legal/personal-data"
    })
    void guestOpensPublicPagesWithoutErrors(String path) {
        Response response = openWithResponse(path);

        assertPublicPageLoaded(response, path);
    }

    @Test
    void guestOpensCoursePageFromCatalog() {
        Response catalogResponse = openWithResponse("/courses");
        assertPublicPageLoaded(catalogResponse, "/courses");

        Locator courseLink = page.locator("article.course-card a[href^='/courses/']").first();
        assertThat(courseLink.count())
                .withFailMessage("На /courses должен быть хотя бы один опубликованный курс для проверки страницы курса")
                .isGreaterThan(0);

        String courseHref = courseLink.getAttribute("href");
        assertThat(courseHref).matches("^/courses/\\d+$");

        courseLink.click();
        page.waitForURL(url(courseHref));

        assertPublicPageWithoutResponse(courseHref);
    }

    @Test
    void switchingLanguageChangesGuestHeaderMenu() {
        Response response = openWithResponse("/");
        assertPublicPageLoaded(response, "/");

        assertGuestHeaderMenu("ru", RU_GUEST_MENU, "Войти", "Регистрация");

        switchLanguage("ky");
        assertGuestHeaderMenu("ky", KY_GUEST_MENU, "Кирүү", "Катталуу");

        switchLanguage("en");
        assertGuestHeaderMenu("en", EN_GUEST_MENU, "Log in", "Sign up");

        switchLanguage("ru");
        assertGuestHeaderMenu("ru", RU_GUEST_MENU, "Войти", "Регистрация");
    }

    @Test
    void languageSwitchWorksAcrossPublicPages() {
        open("/courses");
        switchLanguage("ky");
        assertGuestHeaderMenu("ky", KY_GUEST_MENU, "Кирүү", "Катталуу");

        open("/about");
        assertGuestHeaderMenu("ky", KY_GUEST_MENU, "Кирүү", "Катталуу");

        switchLanguage("en");
        assertGuestHeaderMenu("en", EN_GUEST_MENU, "Log in", "Sign up");

        open("/legal/offer");
        assertGuestHeaderMenu("en", EN_GUEST_MENU, "Log in", "Sign up");

        switchLanguage("ru");
        assertGuestHeaderMenu("ru", RU_GUEST_MENU, "Войти", "Регистрация");
    }

    private Response openWithResponse(String path) {
        return page.navigate(url(path));
    }

    private void switchLanguage(String langCode) {
        Locator langButton = page.locator("#mainNav .lang-switch a[data-lang='" + langCode + "']");
        PlaywrightAssertions.assertThat(langButton).isVisible();
        langButton.click();

        PlaywrightAssertions.assertThat(page.locator("html")).hasAttribute("lang", langCode);
        PlaywrightAssertions.assertThat(page.locator("#mainNav .lang-switch a[data-lang='" + langCode + "']"))
                .hasAttribute("aria-current", "true");
    }

    private void assertGuestHeaderMenu(
            String expectedLang,
            List<String> expectedMenu,
            String expectedLoginText,
            String expectedRegisterText
    ) {
        PlaywrightAssertions.assertThat(page.locator("html")).hasAttribute("lang", expectedLang);

        assertThat(guestMenuItems()).containsExactlyElementsOf(expectedMenu);
        assertThat(page.locator("#mainNav a[href='/login']").innerText().trim()).isEqualTo(expectedLoginText);
        assertThat(page.locator("#mainNav a[href='/register']").innerText().trim()).isEqualTo(expectedRegisterText);

        assertThat(page.locator("#mainNav a[href='/cabinet']").count()).isZero();
        assertThat(page.locator("#mainNav a[href='/curator']").count()).isZero();
        assertThat(page.locator("#mainNav a[href='/admin']").count()).isZero();
    }

    private List<String> guestMenuItems() {
        return page.locator("#mainNav ul.navbar-nav > li > a.nav-link")
                .allInnerTexts()
                .stream()
                .map(text -> text.replaceAll("\\s+", " ").trim())
                .toList();
    }

    private void assertPublicPageLoaded(Response response, String expectedPath) {
        assertThat(response)
                .withFailMessage("Не получен HTTP-ответ для %s", expectedPath)
                .isNotNull();
        assertThat(response.status())
                .withFailMessage("Ожидался HTTP 200 для %s, но получен %d", expectedPath, response.status())
                .isEqualTo(200);

        assertPublicPageWithoutResponse(expectedPath);
    }

    private void assertPublicPageWithoutResponse(String expectedPath) {
        assertThat(page.url())
                .withFailMessage("Гость не должен перенаправляться на /login при открытии %s", expectedPath)
                .doesNotContain("/login");

        PlaywrightAssertions.assertThat(page.locator(".error-page")).hasCount(0);

        String title = page.title();
        assertThat(title)
                .isNotBlank()
                .contains("Brain Ecology")
                .doesNotContain(
                        "Ошибка", "Error", "Ката",
                        "Страница не найдена", "Page not found", "Баракча табылган жок",
                        "Что-то пошло не так", "Something went wrong", "Бир нерсе туура эмес болуп калды",
                        "Доступ запрещён", "Access denied", "Кирүүгө тыюу салынган"
                );

        Locator heading = page.locator("h1").first();
        PlaywrightAssertions.assertThat(heading).isVisible();
        assertThat(heading.innerText().trim())
                .withFailMessage("Заголовок h1 на странице %s не должен быть пустым", expectedPath)
                .isNotBlank();
    }
}