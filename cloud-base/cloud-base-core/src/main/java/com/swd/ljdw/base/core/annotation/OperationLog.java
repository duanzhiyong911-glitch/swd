package com.swd.ljdw.base.core.annotation;

import java.lang.annotation.*;

/**
 * 操作日志
 * @author: saiuna
 * @Date: 2020/9/4  13:41
 */
@Target({ ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {
	
	/** 模块名称 */
	String module() default "";

	/** 功能 */
	String action() default "";


	/** 是否保存请求的参数  */
	boolean isSaveRequestData() default true;
	
}
