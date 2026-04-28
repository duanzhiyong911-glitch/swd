package com.swd.ljdw.device.anno;

import java.lang.annotation.*;

/**
 * Controller层参数SQL注入校验注解
 * 可标注在：类（所有方法生效）、方法（单个方法生效）、参数（单个参数生效）
 *
 * @author yanliang
 */
@Target ({ElementType.TYPE, ElementType.METHOD, ElementType.PARAMETER})
@Retention (RetentionPolicy.RUNTIME)
@Documented
public @interface SqlInjectionCheck {

	/**
	 * 需要检查的参数名称
	 * 默认为空
	 */
	String checkParam () default "";


	/**
	 * 参数描述
	 * 默认为空
	 */
	String desc () default "";
}
