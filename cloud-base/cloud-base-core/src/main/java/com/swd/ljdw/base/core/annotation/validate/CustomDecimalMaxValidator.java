package com.swd.ljdw.base.core.annotation.validate;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CustomDecimalMaxValidator implements ConstraintValidator<DecimalMax, Double> {

    private double  maxValue;

    @Override
    public void initialize(DecimalMax constraintAnnotation) {
        this.maxValue = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(Double value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return value <= maxValue;
    }
}
