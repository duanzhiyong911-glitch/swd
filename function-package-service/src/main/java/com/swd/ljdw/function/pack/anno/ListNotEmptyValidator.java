package com.swd.ljdw.function.pack.anno;

import org.apache.commons.collections.CollectionUtils;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Objects;
import java.util.Set;

public class ListNotEmptyValidator implements ConstraintValidator<ListNotEmpty, Object> {
    @Override
    public void initialize(ListNotEmpty validator) {
        ConstraintValidator.super.initialize(validator);
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (Objects.isNull(value)){
            return false;
        }
        if (value instanceof Set){
            Set list = (Set)value;
            if (CollectionUtils.isEmpty(list)){
                return false;
            }
        } else {
            return false;
        }
        return true;
    }
}

