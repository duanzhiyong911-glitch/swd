package com.swd.ljdw.base.core.annotation;

import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.constant.CommonHandler;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * ElasticJob 参数注解
 * @author ivanhuang
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface FunctionVersionCheck {

    /** 功能ID*/
    long functionId() default 0L;

    /** 是否使用url匹配处理器  false为通用处理器*/
    boolean urlMatch() default false;

    /**通用处理器类型  仅当urlMatch为false生效*/
    CommonHandler commonHandler() default CommonHandler.INFORMATION_CARD;

    /** carId以及Imei字段匹配 */
    String columnKey() default "";

    /** carId以及Imei字段类型匹配 */
    ColumnKeyType columnKeyType() default ColumnKeyType.CARID;

    /** 是否依赖于其他字段判断是否是carId */
    boolean dependColumn() default false;

    /** 其他字段key */
    String dependColumnKey() default "";

    /** 其他字段值是多少为carId */
    String dependColumnValue() default "";

    /**
     * 是否要兼容单设备
     * @return
     */
    boolean includeSingleDevice() default false;

}
