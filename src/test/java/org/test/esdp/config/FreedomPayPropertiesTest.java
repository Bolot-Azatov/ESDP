package org.test.esdp.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.core.io.ClassPathResource;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.impl.FreedomPayServiceImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class FreedomPayPropertiesTest {

    private static final String[] VARIABLES = {
            "FREEDOMPAY_ENABLED",
            "FREEDOMPAY_API_URL",
            "FREEDOMPAY_MERCHANT_ID",
            "FREEDOMPAY_SECRET_KEY",
            "FREEDOMPAY_TESTING_MODE"
    };

    @Test
    void withoutEnvironmentPaymentsAreOffAndNotInTestingMode() throws IOException {
        FreedomPayProperties properties = bind(Map.of());

        assertThat(properties.isEnabled()).isFalse();
        assertThat(properties.isTestingMode()).isFalse();
        assertThat(service(properties).isEnabled()).isFalse();
    }

    @Test
    void configuredEnvironmentEnablesLivePayments() throws IOException {
        FreedomPayProperties properties = bind(Map.of(
                "FREEDOMPAY_ENABLED", "true",
                "FREEDOMPAY_MERCHANT_ID", "123456",
                "FREEDOMPAY_SECRET_KEY", "secret"
        ));

        assertThat(service(properties).isEnabled()).isTrue();
        assertThat(properties.isTestingMode()).isFalse();
        assertThat(properties.getMerchantId()).isEqualTo("123456");
        assertThat(properties.getApiUrl()).isEqualTo("https://api.freedompay.kg");
    }

    @Test
    void testingModeIsOnOnlyWhenSetExplicitly() throws IOException {
        FreedomPayProperties properties = bind(Map.of("FREEDOMPAY_TESTING_MODE", "true"));

        assertThat(properties.isTestingMode()).isTrue();
    }

    @Test
    void enabledWithoutKeysStaysOff() throws IOException {
        FreedomPayProperties properties = bind(Map.of("FREEDOMPAY_ENABLED", "true"));

        assertThat(service(properties).isEnabled()).isFalse();
    }

    @Test
    void dockerComposePassesEveryVariableWithLiveDefault() throws IOException {
        String compose = Files.readString(Path.of("docker-compose.yml"));

        for (String variable : VARIABLES) {
            assertThat(compose).contains(variable + ": ${" + variable + ":-");
        }
        assertThat(compose).contains("FREEDOMPAY_TESTING_MODE: ${FREEDOMPAY_TESTING_MODE:-false}");
    }

    @Test
    void envExampleDocumentsEveryVariable() throws IOException {
        String example = Files.readString(Path.of(".env.example"));

        for (String variable : VARIABLES) {
            assertThat(example).containsPattern("(?m)^" + variable + "=");
        }
        assertThat(example).containsPattern("(?m)^FREEDOMPAY_TESTING_MODE=false$");
        assertThat(example).containsPattern("(?m)^APP_BASE_URL=");
    }

    private FreedomPayProperties bind(Map<String, Object> environmentVariables) throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        environment.getPropertySources().addFirst(
                new SystemEnvironmentPropertySource("test-env", environmentVariables));
        new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yaml"))
                .forEach(environment.getPropertySources()::addLast);
        return Binder.get(environment)
                .bindOrCreate("freedompay", FreedomPayProperties.class);
    }

    private FreedomPayServiceImpl service(FreedomPayProperties properties) {
        return new FreedomPayServiceImpl(properties, mock(OrderService.class), "https://brainecology.kg");
    }
}
