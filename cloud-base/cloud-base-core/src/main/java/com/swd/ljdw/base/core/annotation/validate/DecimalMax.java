package com.swd.ljdw.base.core.annotation.validate;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 数字，最大为value
 * @author liduchang
 * @version 1.0
 * @data 2024/8/18 20:45
 */
@Documented
@Constraint(validatedBy = {CustomDecimalMaxValidator.class})
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@javax.validation.constraints.DecimalMax(value = "") // 初始设定一个默认的正则表达式
public @interface DecimalMax {
    String message() default "Value must be greater than or equal to {value}";
    String transCode() default ""; // 透传的翻译码
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    double value();
}
