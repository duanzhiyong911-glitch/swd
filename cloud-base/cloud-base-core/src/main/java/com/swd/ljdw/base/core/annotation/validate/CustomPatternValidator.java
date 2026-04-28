package com.swd.ljdw.base.core.annotation.validate;

import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CustomPatternValidator implements ConstraintValidator<Pattern, String> {

    private String regexp;

    @Override
    public void initialize(Pattern constraintAnnotation) {
        this.regexp = constraintAnnotation.regexp();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null|| StringUtils.isBlank(regexp)) {
            return false;
        }
        return value.matches(regexp);
    }
}
