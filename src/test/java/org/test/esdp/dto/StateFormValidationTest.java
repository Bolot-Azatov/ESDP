package org.test.esdp.dto;

import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.validation.MessageInterpolatorFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.test.esdp.model.StateScale;

import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StateFormValidationTest {

    private static LocalValidatorFactoryBean validator;

    @BeforeAll
    static void setUp() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames("classpath:messages/common", "classpath:messages/cabinet");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setFallbackToSystemLocale(false);

        validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new MessageInterpolatorFactory(messageSource).getObject());
        validator.afterPropertiesSet();
    }

    @AfterAll
    static void tearDown() {
        validator.close();
    }

    @AfterEach
    void resetLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void newFormStartsInTheMiddleOfScale() {
        StateForm form = new StateForm();

        assertEquals(StateScale.MIDDLE, form.getEnergyLevel());
        assertEquals(StateScale.MIDDLE, form.getStressLevel());
        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void scaleBoundsAreAccepted() {
        StateForm form = new StateForm();
        form.setEnergyLevel(StateScale.MIN);
        form.setMentalClarity(StateScale.MAX);
        form.setStressLevel(StateScale.MIN);
        form.setSleepQuality(StateScale.MAX);

        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void valueOutsideScaleShowsScaleBoundsInRussian() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("ru"));

        assertEquals("Оценка должна быть от " + StateScale.MIN + " до " + StateScale.MAX,
                singleMessage(StateScale.MAX + 1));
    }

    @Test
    void valueOutsideScaleShowsScaleBoundsInKyrgyzAndEnglish() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("ky"));
        assertEquals("Баалоо " + StateScale.MIN + "–" + StateScale.MAX + " аралыгында болушу керек",
                singleMessage(StateScale.MIN - 1));

        LocaleContextHolder.setLocale(Locale.ENGLISH);
        assertEquals("Value must be between " + StateScale.MIN + " and " + StateScale.MAX,
                singleMessage(StateScale.MIN - 1));
    }

    private String singleMessage(int stressLevel) {
        StateForm form = new StateForm();
        form.setStressLevel(stressLevel);

        Set<ConstraintViolation<StateForm>> violations = validator.validate(form);

        assertEquals(1, violations.size());
        return violations.iterator().next().getMessage();
    }
}
