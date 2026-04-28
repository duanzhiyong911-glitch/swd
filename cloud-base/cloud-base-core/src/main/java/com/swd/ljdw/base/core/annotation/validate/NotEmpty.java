package com.swd.ljdw.base.core.annotation.validate;

import org.hibernate.validator.constraints.CompositionType;
import org.hibernate.validator.constraints.ConstraintComposition;
import javax.validation.Constraint;
import javax.validation.Payload;
import javax.validation.ReportAsSingleViolation;
import java.lang.annotation.*;

/**
 * 集合，不为空
 * @author liduchang
 * @version 1.0
 * @data 2024/8/18 20:45
 */
@Documented
@ConstraintComposition(CompositionType.OR)
@org.hibernate.validator.constraints.NotEmpty
@ReportAsSingleViolation
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { })
public @interface NotEmpty {
    String message() default "Field must not be empty";
    String transCode() default ""; // 透传的翻译码
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
