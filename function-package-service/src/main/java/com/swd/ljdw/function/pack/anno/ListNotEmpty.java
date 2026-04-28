package com.swd.ljdw.function.pack.anno;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * @author 李渡昌
 */
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
// 指定校验器
@Constraint(validatedBy = ListNotEmptyValidator.class)
public @interface ListNotEmpty {

    String message() default "校验未通过";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

