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
@Constraint(validatedBy = {CustomPatternValidator.class})
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@javax.validation.constraints.Pattern(regexp = "") // 初始设定一个默认的正则表达式
public @interface Pattern {
    String message() default "Invalid field format";
    String transCode() default ""; // 透传的翻译码
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    String regexp() default ""; // 正则表达式
}
