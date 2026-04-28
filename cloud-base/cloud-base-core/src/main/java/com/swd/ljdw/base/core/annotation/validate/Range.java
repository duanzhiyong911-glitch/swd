package com.swd.ljdw.base.core.annotation.validate;

import javax.validation.Constraint;
import javax.validation.OverridesAttribute;
import javax.validation.Payload;
import javax.validation.ReportAsSingleViolation;
import java.lang.annotation.*;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * @author liduchang
 * @version 1.0
 * @data 2024/8/18 20:45
 */
@Documented
@Constraint(validatedBy = {})
@Target({ FIELD })
@Retention(RUNTIME)
@org.hibernate.validator.constraints.Range
@ReportAsSingleViolation
public @interface Range {
    @OverridesAttribute(
            constraint = org.hibernate.validator.constraints.Range.class,
            name = "min"
    )
    long min() default 0L;

    @OverridesAttribute(
            constraint = org.hibernate.validator.constraints.Range.class,
            name = "max"
    )
    long max() default Long.MAX_VALUE;

    String message() default "must be between {min} and {max}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    String transCode() default ""; // 透传的翻译码

    // 重复注解
    @Target({METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER})
    @Retention(RUNTIME)
    @Documented
    public @interface List {
        Range[] value();
    }
}
