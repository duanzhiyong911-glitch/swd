package com.swd.ljdw.base.core.annotation.validate;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CustomDecimalMinValidator implements ConstraintValidator<DecimalMin, Double> {

    private double  minValue;

    @Override
    public void initialize(DecimalMin constraintAnnotation) {
        this.minValue = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(Double value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return value >= minValue;
    }
}
