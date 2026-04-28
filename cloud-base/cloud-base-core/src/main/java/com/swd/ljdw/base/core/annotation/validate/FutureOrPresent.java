package com.swd.ljdw.base.core.annotation.validate;

import org.hibernate.validator.constraints.CompositionType;
import org.hibernate.validator.constraints.ConstraintComposition;

import javax.validation.Constraint;
import javax.validation.Payload;
import javax.validation.ReportAsSingleViolation;
import java.lang.annotation.*;

/**
 * 	时间将来或者现在
 * @author liduchang
 * @version 1.0
 * @data 2024/8/18 20:45
 */
@Documented
@ConstraintComposition(CompositionType.OR)
@javax.validation.constraints.FutureOrPresent
@ReportAsSingleViolation
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { })
public @interface FutureOrPresent {
    String message() default "Field date must be future or present";
    String transCode() default ""; // 透传的翻译码
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
