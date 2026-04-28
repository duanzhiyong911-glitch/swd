package com.swd.ljdw.device.anno;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Shared {

    //分享的名称
    String name() default "";

    //是否分享，默认true
    boolean enabled() default true;
}
