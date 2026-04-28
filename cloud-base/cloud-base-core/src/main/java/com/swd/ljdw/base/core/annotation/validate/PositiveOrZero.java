package com.swd.ljdw.base.core.annotation.validate;

import org.hibernate.validator.constraints.CompositionType;
import org.hibernate.validator.constraints.ConstraintComposition;

import javax.validation.Constraint;
import javax.validation.Payload;
import javax.validation.ReportAsSingleViolation;
import java.lang.annotation.*;

/**
 * 数字，正数或0
 * @author liduchang
 * @version 1.0
 * @data 2024/8/18 20:45
 */
@Documented
@ConstraintComposition(CompositionType.OR)
@javax.validation.constraints.PositiveOrZero
@ReportAsSingleViolation
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { })
public @interface PositiveOrZero {
    String message() default "Field must be positive or zero";
    String transCode() default ""; // 透传的翻译码
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
