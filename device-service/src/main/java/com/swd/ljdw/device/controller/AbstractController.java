package com.swd.ljdw.device.controller;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.RoleUtils;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.Preference;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ToClientUserCarBoundService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.LogUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.List;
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
	private CarService carService;

	@Autowired
	private AuthService authService;
	@Autowired
	private UserService userService;
	@Autowired
	private HttpServletRequest httpRequest;
	@Autowired
	private ToClientUserCarBoundService toClientUserCarBoundService;
	@Autowired
	private RemoteUserPerfenceService userPerfenceService;

	@Value("${spring.profiles.active}")
	private String environment;

	/**
	 * @deprecated use {@link AbstractController#getTokenUser()}
	 */
	@Deprecated
	protected User getUser() {
		String userInfo = httpRequest.getHeader("userInfo");
		try {
			userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
		} catch (UnsupportedEncodingException e) {
			log.error("编码错误，e=" + e);
		}
		return Optional.ofNullable(userInfo)
				.map(val -> JacksonUtils.getJsonToBean(val, User.class))
				.orElse(null);
	}

	/**此方法作为新方法，将替换上面的getUser*/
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
		String userInfo = httpRequest.getHeader("userInfo");
		try {
			userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
		} catch (UnsupportedEncodingException e) {
			log.error("编码错误，e=" + e);
		}
		ToClientUser toClientUser = Optional.ofNullable(userInfo)
				.map(val -> JacksonUtils.getJsonToBean(val, ToClientUser.class))
				.filter(val -> Objects.equals(val.getUserType(), UserConstant.ACCOUNT_CLIENT_USER)
						|| Objects.equals(val.getUserType(), UserConstant.ACCOUNT_CAR))
				.orElse(null);
		if (Objects.isNull(toClientUser)) {
			throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
		}
		return toClientUser;
	}

	private String getRequestToken(HttpServletRequest httpRequest) {
		//从header中获取token
		String token = httpRequest.getHeader("token");

		//如果header中不存在token，则从参数中获取token
		if (StringUtil.isBlank(token)) {
			token = httpRequest.getParameter("token");
		}
		//用户分享生成的token只允许放在header中
		if(StringUtil.isBlank(token)){
			token = httpRequest.getHeader("sharedToken");
		}
		return token;
	}
	
	protected void setUserPerfence(TokenUser user) {
		List<RemoteUserperfenceDto> userperfences = userPerfenceService.getByUserIdFeign(user.getUserId(), FkIdType.fromUserType(user.getUserType())).getData();
		for (RemoteUserperfenceDto userperfence : userperfences) {
			if (Preference.TIME_FORMAT.ID.equals(userperfence.getPerfenceId())) {
				user.setTimeScale(userperfence.getPerfenceString());
			}
			if (Preference.Mileage.ID.equals(userperfence.getPerfenceId())) {
				user.setMileageUnit(userperfence.getPerfenceString());
			}
		}
		user.setTimeScale(Objects.isNull(user.getTimeScale()) ? Preference.TIME_FORMAT.DEFAULT_VALUE : user.getTimeScale());
		user.setMileageUnit(Objects.isNull(user.getMileageUnit()) ? Preference.Mileage.DEFAULT_VALUE : user.getMileageUnit());
	}

	private String getRequestToken() {
		HttpServletRequest httpRequest = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
		//从header中获取token
		String token = httpRequest.getHeader("token");

		//如果header中不存在token，则从参数中获取token
		if (StrUtil.isBlank(token)) {
			token = httpRequest.getParameter("token");
		}
		//用户分享生成的token只允许放在header中
		if(StrUtil.isBlank(token)){
			token = httpRequest.getHeader("sharedToken");
		}
		return token;
	}

	/**
	 * 校验C端用户是否有操作车辆的权限
	 */
	protected void authToClientUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId) {
		if (userId.equals(targetUserId)) {
			return;
		}
		if (userType.equals(UserConstant.ACCOUNT_CAR)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		if (!targetUserType.equals(UserConstant.ACCOUNT_CAR)) {
			LogUtil.error("用户{}对目标用户{}进行操作被拦截，原因：目标用户类型不属于车辆用户", userId, targetUserId);
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		Boolean boundFlag = toClientUserCarBoundService.authUserCarBound(userId, targetUserId);
		if (!boundFlag) {
			LogUtil.error("用户{}对目标设备{}进行操作被拦截，原因：目标设备不属于该用户", userId, targetUserId);
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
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

	protected Long getUserId() {
		return getUser().getUserId();
	}

	protected Integer getUserType() {
		return getUser().getUserType();
	}

	/**
	 * 校验用户是否有操作车辆的权限
	 */
	protected void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId) {
		authService.authUserOperaCar(userType, userId, targetUserType, targetUserId);
	}

//	/**
//	 * 校验用户是否是通过IMEI登录的用户，宜农科技下级，则没有权限
//	 */
//	protected void authUserOperaCarSpecific(User user, Car carDB) {
//		authService.authUserOperaCarSpecific(user, carDB);
//	}

	/***
	 * 校验用户是否有操作车辆的权限
	 */
	protected void authUserOperaCar(TokenUser user, Long carId) {
		authService.checkDeviceAuth(user, carId);
	}

	/**
	 * 检查是不是体验用户
	 * @param user
	 */
	protected void demoCheck(User user) {
		userService.demoCheck(BeanUtil.copyToEntity(user, UserDto.class));
	}

	protected Long getCarId(Long carId, String imei){
		User userToken = getUser();
		Long carId1;
		/** 判断是否单车用户 */
		if (UserConstant.ACCOUNT_CAR == userToken.getUserType()) {
			carId1 = userToken.getUserId();
		} else {
			if (carId == null && StringUtil.isEmpty(imei)) {
				throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
			} else if (carId == null && StringUtil.isNotEmpty(imei)) {
				CarDto carDto = carService.getBasebyImei(imei);
				if (StringUtils.isEmpty(carDto)) {
					throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
				}
				carId1 = carDto.getCarId();
			} else {
				carId1 = carId;
			}
		}
		return carId1;
	}

	protected void isAdmin() {
		User userToken = getUser();
		if (!RoleUtils.isAdmin(userToken.getUserId())) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
	}
}
