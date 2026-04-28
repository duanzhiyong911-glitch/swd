package com.swd.ljdw.base.core.annotation;

import com.swd.ljdw.commons.pojo.TokenUser;

import java.lang.annotation.*;

/**
 * @author 李渡昌
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PARAMETER})
public @interface GetSassTokenUser {

    /** 是否需要 */
    boolean required() default false;

    /** 类型 */
    Class calssType() default TokenUser.class;

}