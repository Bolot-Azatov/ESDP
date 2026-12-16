package org.test.esdp.e2e;

import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

class HomePageE2eTest extends E2eTestBase {

    @Test
    void homePageOpensWithTitle() {
        open("/");

        assertThat(page).hasTitle(Pattern.compile("Brain Ecology"));
        assertThat(page.locator("#heroTitle")).isVisible();
    }
}
