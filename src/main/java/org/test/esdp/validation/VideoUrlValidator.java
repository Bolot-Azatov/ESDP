package org.test.esdp.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.test.esdp.util.VideoUrls;

public class VideoUrlValidator implements ConstraintValidator<VideoUrl, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return VideoUrls.isAllowed(value);
    }
}
