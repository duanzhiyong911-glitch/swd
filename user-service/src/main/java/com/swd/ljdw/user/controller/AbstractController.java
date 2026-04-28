package com.swd.ljdw.user.controller;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.Preference;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.Userperfence;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
	private RedisService redisServer;
	@Autowired
	private HttpServletRequest httpRequest;

	@Value("${spring.profiles.active}")
	private String environment;
	@Autowired
	private UserPerfenceService userPerfenceService;

	/**此方法被废弃，用下面getTokenUser新方法*/
	@Deprecated
	protected User getUser() {
		return Optional.ofNullable(getTokenUser())
				.map(val -> BeanUtil.copyToEntity(val, User.class))
				.orElse(null);
	}

    /**此方法作为新方法，将替换上面的getUser*/
	protected TokenUser getTokenUser() {
		String userInfo = httpRequest.getHeader("userInfo");
		try {
			userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
		} catch (UnsupportedEncodingException e) {
			log.error("编码错误，e=" + e);
		} catch (Exception e) {
			log.warn("请求头无userInfo");
		}
		return Optional.ofNullable(userInfo)
				.map(val -> JSON.parseObject(val, TokenUser.class))
				.orElse(null);
	}
	
	protected void setUserPerfence(TokenUser user) {
		List<Userperfence> userperfences = userPerfenceService.getByUserId(user.getUserId(), FkIdType.fromUserType(user.getUserType()));
		for (Userperfence userperfence : userperfences) {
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
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		return toClientUser;
	}

	protected Long getToClientUserId() {
		return getToClientUser().getUserId();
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

	protected Long getUserId() {
		return getUser().getUserId();
	}

	protected Long getEntId() {
		return getUser().getEntId();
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

	/**
	 * 校验用户是否有操作车辆的权限  有返回值
	 */
	protected Boolean AuthUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId) {
		return authService.AuthUserOperaCar(userType, userId, targetUserType, targetUserId);
	}

	/***
	 * 校验用户是否有操作车辆的权限
	 */
	protected void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId, Long parentId) {
		authService.authUserOperaCar(userType, userId, targetUserType, targetUserId, parentId);
	}

	/**
	 * 检查是不是体验用户
	 * @param user
	 */
	protected void demoCheck(User user) {
		userService.demoCheck(user);
	}

	protected Long getCarId(Long carId, String imei){
		User userToken = getUser();
		Long carId1 = null;
		/** 判断是否单车用户 */
		if (UserConstant.ACCOUNT_CAR.equals(userToken.getUserType())) {
			carId1 = userToken.getUserId();
		} else {
			if (carId == null && StringUtil.isEmpty(imei)) {
				throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
			} else if (carId == null && StringUtil.isNotEmpty(imei)) {
				CarDto carDto = carService.getByImei(imei);
				if (Objects.isNull(carDto)) {
					throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
				}
				carId1 = carDto.getCarId();
			} else {
				carId1 = carId;
			}
		}
		return carId1;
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

}
