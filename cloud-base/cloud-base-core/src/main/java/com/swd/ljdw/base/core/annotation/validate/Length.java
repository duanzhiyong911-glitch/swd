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
@Constraint(validatedBy = {CustomLengthValidator.class})
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@org.hibernate.validator.constraints.Length
public @interface Length {
    String message() default "Field must not be blank";
    String transCode() default ""; // 透传的翻译码
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    int min() default 0; // 最小长度
    int max() default Integer.MAX_VALUE; // 最大长度
}
