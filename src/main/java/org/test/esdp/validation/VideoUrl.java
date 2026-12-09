package org.test.esdp.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = VideoUrlValidator.class)
public @interface VideoUrl {

    String message() default "{admin.validation.videoUrl}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
