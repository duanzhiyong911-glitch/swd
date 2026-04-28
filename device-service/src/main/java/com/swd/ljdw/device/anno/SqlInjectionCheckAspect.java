package com.swd.ljdw.device.anno;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.util.SqlInjectionGuard;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Parameter;
import java.net.URLDecoder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @description: sql注入校验切面
 * @author: yanliang
 * @create: 2025-12-09 13:59
 **/
@Slf4j
@Aspect
@Component
public class SqlInjectionCheckAspect {

	@Resource
	private SqlInjectionGuard sqlInjectionGuard;

	@Resource
	private HttpServletRequest httpRequest;

	public static final String WARING_MSG = "[用户=%s id=%d] 请求接口[%s] 参数[%s] 存在SQL注入风险：%s";

	public static final String USERINFO = "userInfo";
	/**
	 * 切入点：标注了@SqlInjectionCheck的Controller方法
	 */
	@Pointcut("@annotation(com.swd.ljdw.device.anno.SqlInjectionCheck) || @within(com.swd.ljdw.device.anno.SqlInjectionCheck)")
	public void sqlInjectionCheckPointcut() {}


	/**
	 * 前置通知：校验参数是否包含SQL注入风险
	 * @param joinPoint 切入点
	 */
	@Before("sqlInjectionCheckPointcut()")
	public void beforeSqlInjectionCheck (JoinPoint joinPoint) {

		TokenUser tokenUser = getTokenUser();
		Long      userId    = Objects.nonNull(tokenUser) ? tokenUser.getUserId() : null;
		String    userName  = Objects.nonNull(tokenUser) ? tokenUser.getUserName() : null;
		String    url       = httpRequest.getRequestURI();


		// 获取方法签名和注解配置
		MethodSignature signature = (MethodSignature) joinPoint.getSignature();
		SqlInjectionCheck config = signature.getMethod().getAnnotation(SqlInjectionCheck.class);

		if (Objects.isNull(config) || StringUtils.isBlank(config.checkParam())) {
			return;
		}

		String checkParam = config.checkParam();
		// 3. 解析方法参数（重点识别@RequestBody参数）
		Parameter[] parameters = signature.getMethod().getParameters();
		Object[]    args       = joinPoint.getArgs();

		for (int i = 0; i < parameters.length; i++) {
			Parameter param = parameters[i];
			String paramName = param.getName();
			Object paramValue = args[i];
			if (Objects.isNull(paramValue)) {
				continue;
			}
			// POST请求体 @RequestBody标注的参数（DTO对象）
			if (param.isAnnotationPresent(RequestBody.class)) {
				//反射获取校验参数
				List<String> checkParams = extractCheckParams(paramValue, checkParam);
				if (CollectionUtils.isEmpty(checkParams)) {
					continue;
				}
				boolean isSqlInjection = checkParams.stream().anyMatch(sqlInjectionGuard::isSqlInjection);
				if (isSqlInjection) {
					log.warn(String.format(WARING_MSG, userName, userId, url, checkParam, checkParams.get(0)));
					throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
				}
			} else if (paramName.equals(checkParam)) {
				//非@RequestBody参数（如普通String/Integer），沿用原有校验逻辑
				if (sqlInjectionGuard.isSqlInjection((String) paramValue)) {
					log.warn(String.format(WARING_MSG, userName, userId, url, checkParam, paramValue));
					throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
				}
			}
		}
	}



	/**
	 * 从参数中提取需要检查的参数列表
	 * 优化：减少JSON转换开销
	 */
	private List<String> extractCheckParams(Object paramValue, String checkParam) {
		try {
			// 尝试直接获取字段值（避免JSON序列化）
			java.lang.reflect.Field field = paramValue.getClass().getDeclaredField(checkParam);
			field.setAccessible(true);
			Object value = field.get(paramValue);

			if (value instanceof List) {
				return (List<String>) value;
			} else if (value instanceof String) {
				return JSON.parseArray((String) value, String.class);
			}
		} catch (Exception e) {
			// 反射失败时回退到JSON方式
			log.debug("反射获取参数失败，回退到JSON方式: {}", e.getMessage());
		}

		// 回退方案：使用JSON序列化
		JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(paramValue));
		if (!jsonObject.containsKey(checkParam)) {
			return null;
		}
		return JSON.parseArray(jsonObject.getString(checkParam), String.class);
	}


	private TokenUser getTokenUser () {
		String userInfo = httpRequest.getHeader(USERINFO);
		try {
			userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
		}
		catch (UnsupportedEncodingException e) {
			log.error("编码错误，e=" + e);
		}
		return Optional.ofNullable(userInfo).map(val -> JSON.parseObject(val, TokenUser.class)).orElse(null);
	}
}
