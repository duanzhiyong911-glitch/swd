package com.swd.ljdw.device.util;

import com.swd.ljdw.device.config.SqlInjectionGuardProperties;
import com.swd.ljdw.device.enums.SqlInjection;
import com.swd.ljdw.device.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * @description: 优化后的SQL注入防护类
 * @author: yanliang
 * @create: 2025-12-05 17:24
 **/
@Slf4j
@Component
public class SqlInjectionGuard {

	@Resource
	private SqlInjectionGuardProperties sqlInjectionGuardProperties;

	@Resource
	private RedisService redisService;

	// 正则缓存（预编译，提升性能）
	private final Map<String, Pattern> patternCache = new ConcurrentHashMap<>();

	public static final Integer SQL_INJECTION_CACHE_TIMEOUT = 60 * 60;

	private final String PREFIX_KEY = "sql_guard_%s";

	/**
	 * 核心校验方法（通用，支持任意参数）
	 *
	 * @param paramValue 参数值
	 * @return 是否为SQL注入
	 */
	public boolean isSqlInjection (String paramValue) {

		if (StringUtils.isBlank(paramValue)) {
			return false;
		}
		String key = String.format(PREFIX_KEY, paramValue);
		String flag = redisService.get(key);
		if (StringUtils.isNotBlank(flag)) {
			return Boolean.parseBoolean(flag);
		}

		try {
			// 拦截校验规则
			boolean checkResult = checkForceInterceptRules(paramValue);

			//该参数校验结果是true，则直接缓存该值校验结果，下次请求直接返回，有效期1小时
			//该参数校验结果是false，则直接缓存该值校验结果，下次请求直接返回，有效期10分钟
			int     timeout     = checkResult ? SQL_INJECTION_CACHE_TIMEOUT : 60 * 10;
			String  booleanStr  = checkResult ? "true" : "false";
			redisService.add(key, booleanStr, timeout);
			return checkResult;
		}
		catch (Exception e) {
			// 记录拦截审计日志
			log.warn("SQL注入拦截触发：{}", e.getMessage());
			throw e;
		}
	}

	/**
	 * 强制拦截规则（必拦，无任何误判可能）
	 */
	private boolean checkForceInterceptRules (String paramValue) {

		// 规则1：资源消耗函数（sleep/benchmark等）
		return matchRegex(SqlInjection.RESOURCE_FUNC.getRuleId(), sqlInjectionGuardProperties.getResourceFunc(), paramValue)
				//规则2：运算符+函数/括号组合（XOR(、AND(等）
				|| matchRegex(SqlInjection.OP_FUNC_COMBINATION.getRuleId(), sqlInjectionGuardProperties.getOpFuncCombination(), paramValue)
				//规则3：恶意语法符号（;、--、union select等）
				|| matchRegex(SqlInjection.MALICIOUS_SYNTAX.getRuleId(), sqlInjectionGuardProperties.getMaliciousSyntax(), paramValue);
	}

	/**
	 * 正则匹配（缓存预编译的Pattern，提升性能）
	 */
	private boolean matchRegex (String ruleId, String regex, String content) {

		Pattern pattern = patternCache.computeIfAbsent(ruleId, k -> Pattern.compile(regex));
		return pattern.matcher(content).find();
	}

	public String validate (String paramName, String paramValue) {

		return validate(paramName, paramValue);
	}

}
