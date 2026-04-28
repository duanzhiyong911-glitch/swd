package com.swd.ljdw.base.core.annotation.validate;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CustomMaxValidator implements ConstraintValidator<Max, Long> {

    private long maxValue;

    @Override
    public void initialize(Max constraintAnnotation) {
        this.maxValue = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(Long value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return value <= maxValue;
    }
}
