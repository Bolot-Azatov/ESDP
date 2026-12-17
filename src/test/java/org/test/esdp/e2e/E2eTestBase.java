package org.test.esdp.e2e;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.impl.driver.Driver;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.test.esdp.repository.CategoryRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.UserRepository;

import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("e2e")
public abstract class E2eTestBase {

    private static final Map<String, String> SKIP_DOWNLOAD =
            Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1");
    private static final Path SCREENSHOT_DIR = Path.of("target", "e2e-screenshots");

    private static boolean chromiumInstalled;
    private static Playwright playwright;
    private static Browser browser;

    @LocalServerPort
    private int port;

    @Autowired private JdbcTemplate e2eJdbcTemplate;
    @Autowired private UserRepository e2eUserRepository;
    @Autowired private CategoryRepository e2eCategoryRepository;
    @Autowired private CourseRepository e2eCourseRepository;
    @Autowired private EnrollmentRepository e2eEnrollmentRepository;
    @Autowired private PasswordEncoder e2ePasswordEncoder;

    protected BrowserContext context;
    protected Page page;

    @RegisterExtension
    final AfterTestExecutionCallback screenshotOnFailure = extensionContext -> {
        if (extensionContext.getExecutionException().isPresent() && page != null && !page.isClosed()) {
            String name = extensionContext.getRequiredTestClass().getSimpleName() + "-"
                    + extensionContext.getRequiredTestMethod().getName() + "-"
                    + extensionContext.getDisplayName();
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(SCREENSHOT_DIR.resolve(name.replaceAll("[^\\w.-]+", "_") + ".png"))
                    .setFullPage(true));
        }
    };

    @BeforeAll
    static void openBrowser() throws Exception {
        installChromium();
        playwright = Playwright.create(new Playwright.CreateOptions().setEnv(SKIP_DOWNLOAD));
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
    }

    @AfterAll
    static void closeBrowser() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    private static synchronized void installChromium() throws Exception {
        if (chromiumInstalled || System.getenv("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD") != null) {
            return;
        }
        Driver driver = Driver.ensureDriverInstalled(Collections.emptyMap(), false);
        ProcessBuilder builder = driver.createProcessBuilder();
        builder.command().add("install");
        builder.command().add("chromium");
        builder.inheritIO();
        int code = builder.start().waitFor();
        if (code != 0) {
            throw new IllegalStateException("Не удалось установить Chromium для E2E-тестов, код " + code);
        }
        chromiumInstalled = true;
    }

    @BeforeEach
    void prepareTestData() {
        E2eTestData.seed(e2eJdbcTemplate, e2eUserRepository, e2eCategoryRepository,
                e2eCourseRepository, e2eEnrollmentRepository, e2ePasswordEncoder);
    }

    @BeforeEach
    void openPage() {
        context = browser.newContext(new Browser.NewContextOptions().setLocale("ru-RU"));
        page = context.newPage();
    }

    @AfterEach
    void closePage() {
        context.close();
    }

    protected String url(String path) {
        return "http://localhost:" + port + path;
    }

    protected void open(String path) {
        page.navigate(url(path));
    }

    protected void loginAs(String email, String password) {
        open("/login");
        Locator form = page.locator("form.auth-form");
        form.locator("input[name=email]").fill(email);
        form.locator("input[name=password]").fill(password);
        form.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Войти")).click();
        page.waitForURL(url("/"));
    }
}
