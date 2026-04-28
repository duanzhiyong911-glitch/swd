package com.swd.ljdw.base.core.annotation.validate;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * @author liduchang
 * @version 1.0
 * @data 2024/8/18 20:45
 */
@Documented
@Constraint(validatedBy = {CustomMaxValidator.class})
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@javax.validation.constraints.Max(value = 0) // 初始设定一个默认的正则表达式
public @interface Max {
    String message() default "Value must be greater than or equal to {value}";
    String transCode() default ""; // 透传的翻译码
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    long value() default 0; // 最大值
}
