package com.swd.ljdw.function.pack.controller;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.util.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Objects;
import java.util.Optional;

/**
 * Controller公共组件
 *
 * @author saiuna
 */
@Slf4j
public abstract class AbstractController {

	@Autowired
	private HttpServletRequest httpRequest;

	@Value("${spring.profiles.active}")
	private String environment;

	protected TokenUser getTokenUser() {
		String userInfo = httpRequest.getHeader("userInfo");
		try {
			userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
		} catch (UnsupportedEncodingException e) {
			log.error("编码错误，e=" + e);
		}
		return Optional.ofNullable(userInfo)
				.map(val -> JSON.parseObject(val, TokenUser.class))
				.orElse(null);
	}

	protected ToClientUser getToClientUser() {
		TokenUser tokenUser = getTokenUser();
		if (Objects.isNull(tokenUser)
				|| (!Objects.equals(tokenUser.getUserType(), UserConstant.USER_TYPE_CAR)
						&& !Objects.equals(tokenUser.getUserType(), UserConstant.USER_TYPE_CLIENT))) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		return BeanUtil.copyToEntity(tokenUser, ToClientUser.class);
	}

	protected String getLang() {
		ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		String lang = "";
		if (Objects.nonNull(servletRequestAttributes)) {
			lang = servletRequestAttributes.getRequest().getHeader("Accept-Language");
			if (StrUtil.isBlank(lang)) {
				lang = Objects.equals(SysConstant.PROFILE_ABROAD, environment) ? "en" : "cn";
			}
		}
		return lang;
	}

	/**
	 * 获取客户端类型（pc、android、ios）
	 */
	protected String getClientType() {
		ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		String clientType = "";
		if (Objects.nonNull(servletRequestAttributes)) {
			clientType = servletRequestAttributes.getRequest().getHeader("clientType");
		}
		return clientType;
	}

//	protected Long getCarId(Long carId, String imei) {
//		if (Objects.nonNull(carId)) {
//			return carId;
//		}
//		ToClientUser toClientUser = getToClientUser();
//		// 单车用户则userId是carId
//		if (UserConstant.ACCOUNT_CAR.equals(toClientUser.getUserType())) {
//			return toClientUser.getUserId();
//		}
//		if (CharSequenceUtil.isEmpty(imei)) {
//			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
//		}
//		Car car = remoteCarService.getByImei(imei);
//		if (Objects.isNull(car)) {
//			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//		}
//		return car.getCarId();
//	}
//
//
//	protected Long getToClientUserId() {
//		return getToClientUser().getUserId();
//	}
//
//	protected Integer getToClientUserType() {
//		return getToClientUser().getUserType();
//	}

	/**
	 * C端APP-判断是否体验到期
	 */
//	protected void validService(Long carId){
//		User user = getUser();
//		Integer serviceStatus = toClientCarService.validService(carId);
//		if (serviceStatus.equals(CarServiceStatusConstant.CAR_EXPERIENCE_EXPIRED)) {
//			throw new BaseException(FunctionPackageErrorType.CAR_EXPERIENCE_EXPIRED);
//		}
//	}
//
//	/**
//	 * 校验C端用户是否有操作车辆的权限
//	 */
//	protected Boolean AuthToClientUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId) {
//		if (userId.equals(targetUserId)) {
//			return Boolean.TRUE;
//		}
//		if (userType.equals(UserConstant.ACCOUNT_CAR)) {
//			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//		}
//		if (!targetUserType.equals(UserConstant.ACCOUNT_CAR)) {
//			log.error("用户{}对目标用户{}进行操作被拦截", userId, targetUserId);
//			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//		}
//		return toClientUserCarBoundService.authUserCarBound(userId, targetUserId);
//	}
//
//	/**
//	 * 校验C端用户是否有操作车辆的权限
//	 */
//	protected void authToClientUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId) {
//		if (userId.equals(targetUserId)) {
//			return;
//		}
//		if (userType.equals(UserConstant.ACCOUNT_CAR)) {
//			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//		}
//		if (!targetUserType.equals(UserConstant.ACCOUNT_CAR)) {
//			log.error("用户{}对目标用户{}进行操作被拦截，原因：目标用户类型不属于车辆用户", userId, targetUserId);
//			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//		}
//		Boolean boundFlag = toClientUserCarBoundService.authUserCarBound(userId, targetUserId);
//		if (!boundFlag) {
//			log.error("用户{}对目标设备{}进行操作被拦截，原因：目标设备不属于该用户", userId, targetUserId);
//			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//		}
//	}
}
