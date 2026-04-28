package com.swd.ljdw.base.core.annotation.validate;

import org.hibernate.validator.constraints.CompositionType;
import org.hibernate.validator.constraints.ConstraintComposition;

import javax.validation.Constraint;
import javax.validation.OverridesAttribute;
import javax.validation.Payload;
import javax.validation.ReportAsSingleViolation;
import java.lang.annotation.*;

/**
 * min<=value<=max
 * @author liduchang
 * @version 1.0
 * @data 2024/8/18 20:45
 */
@Documented
@ConstraintComposition(CompositionType.OR)
@javax.validation.constraints.Size // 初始设定一个默认的正则表达式
@ReportAsSingleViolation
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
public @interface Size {
    String message() default "Size must be between {min} and {max}";
    String transCode() default ""; // 透传的翻译码
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    @OverridesAttribute(
            constraint = javax.validation.constraints.Size.class,
            name = "min"
    )
    int min() default 0;
    @OverridesAttribute(
            constraint = javax.validation.constraints.Size.class,
            name = "max"
    )
    int max() default Integer.MAX_VALUE;
}
