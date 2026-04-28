package com.swd.ljdw.device.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @description: sql注入正则校验配置
 * @author: yanliang
 * @create: 2025-12-05 17:16
 **/
@RefreshScope
@Configuration
@Data
@ConfigurationProperties (prefix = "sql.injection.guard")
public class SqlInjectionGuardProperties {

	/**
	 * 资源函数
	 * 核心恶意函数正则（sleep/benchmark等
	 */
	private String resourceFunc="(?i)(sleep|benchmark|pg_sleep|waitfor delay)\\s*\\(";

	/**
	 * 运算符+函数/括号组合正则
	 */
	private String opFuncCombination="(?i)(xor|and|or)\\s*\\(|\\(\\s*(xor|and|or)\\s*";

	/**
	 * 语法级SQL运算符正则（单词边界）
	 */
	private String sqlOperator="(?i)\\b(xor|and|or)\\b";

	/**
	 * 恶意语法符号正则
	 */
	private String maliciousSyntax="(?i)(\\(\\s*if\\(|union select|;|--|/\\*|\\*/)";
}
