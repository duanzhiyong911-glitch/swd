package com.swd.ljdw.base.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 本注解的作用：标记需要加入失效清单的token。
 * 已知情况：
 * 1、删除成员后，该成员对应的所有token失效。
 * 2、修改密码后，该成员对应的所有token失效。
 * 3、重置密码后，该成员对应的所有token失效。
 * 4、禁用企业后，企业下的所有成员的所有token失效
 *
 * @author huangjd
 * @date 2024/7/15 14:05
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface InvalidateToken {
    /**
     * 标识是不是企业类型操作，默认是false：
     * 1、如果是禁用企业，那么需要将企业下的所有成员的token加入失效清单。isEnterprise设置为true
     *
     * @return
     */
    boolean isEnterprise() default false;

    /**
     * 标识是不是成员类型操作，默认是false：例如删除成员
     * @return
     */
    boolean isEmployee() default false;

    /**
     * 标识是不是重置客户密码，默认是false
     * @return
     */
    boolean isUser() default false;
}
