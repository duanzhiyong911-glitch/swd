package com.swd.ljdw.base.core.annotation.validate;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CustomSizeValidator implements ConstraintValidator<Size, Double> {

    private double minSize;
    private double maxSize;

    @Override
    public void initialize(Size constraintAnnotation) {
        this.minSize = constraintAnnotation.min();
        this.maxSize = constraintAnnotation.max();
    }

    @Override
    public boolean isValid(Double value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return value >= minSize && value <= maxSize;
    }
}
