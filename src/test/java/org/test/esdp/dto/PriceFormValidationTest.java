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
import org.test.esdp.model.Product;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PriceFormValidationTest {

    private static LocalValidatorFactoryBean validator;

    @BeforeAll
    static void setUp() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames("classpath:messages/common", "classpath:messages/admin");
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
    void validBoundaryPricesPassForCourseAndProduct() {
        assertTrue(validator.validate(courseForm(new BigDecimal("99999999.99"))).isEmpty());
        assertTrue(validator.validate(courseForm(BigDecimal.ZERO)).isEmpty());

        assertTrue(validator.validate(productForm(new BigDecimal("99999999.99"))).isEmpty());
        assertTrue(validator.validate(productForm(BigDecimal.ZERO)).isEmpty());
    }

    @Test
    void tooManyIntegerOrFractionDigitsFailOnPriceField() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("ru"));

        assertPriceViolation(courseForm(new BigDecimal("1000000000")),
                "Цена не должна превышать 99 999 999.99 и содержать больше 2 знаков после запятой");
        assertPriceViolation(courseForm(new BigDecimal("100.123")),
                "Цена не должна превышать 99 999 999.99 и содержать больше 2 знаков после запятой");

        assertPriceViolation(productForm(new BigDecimal("1000000000")),
                "Цена не должна превышать 99 999 999.99 и содержать больше 2 знаков после запятой");
        assertPriceViolation(productForm(new BigDecimal("100.123")),
                "Цена не должна превышать 99 999 999.99 и содержать больше 2 знаков после запятой");
    }

    @Test
    void digitsErrorIsTranslatedInKyrgyzAndEnglish() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("ky"));
        assertPriceViolation(courseForm(new BigDecimal("1000000000")),
                "Баасы 99 999 999.99 дан ашпашы жана үтүрдөн кийин 2 белгиден көп болбошу керек");

        LocaleContextHolder.setLocale(Locale.ENGLISH);
        assertPriceViolation(productForm(new BigDecimal("1000000000")),
                "Price must not exceed 99,999,999.99 with up to 2 decimal places");
    }

    private <T> void assertPriceViolation(T form, String expectedMessage) {
        Set<ConstraintViolation<T>> violations = validator.validate(form);
        assertEquals(1, violations.size());
        ConstraintViolation<T> violation = violations.iterator().next();
        assertEquals("price", violation.getPropertyPath().toString());
        assertEquals(expectedMessage, violation.getMessage());
    }

    private CourseForm courseForm(BigDecimal price) {
        CourseForm form = new CourseForm();
        form.setCategoryId(1L);
        form.setTitle("Нейрофитнес");
        form.setPrice(price);
        form.setCurrency("KGS");
        form.setAccessDurationDays(90);
        return form;
    }

    private ProductForm productForm(BigDecimal price) {
        ProductForm form = new ProductForm();
        form.setTitle("Гайд по сну");
        form.setProductType(Product.ProductType.GUIDE);
        form.setPrice(price);
        form.setCurrency("KGS");
        return form;
    }
}