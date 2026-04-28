package com.swd.ljdw.location.controller;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.Preference;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.location.convertor.UserConvertor;
import com.swd.ljdw.location.entity.dto.appToClient.ToClientUser;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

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
    private HttpServletRequest httpRequest;

    @Autowired
    private CarService carService;
    
    @Autowired
    private RemoteUserPerfenceService userPerfenceService;

    @Deprecated
    protected UserDto getUser() {
        String userInfo = httpRequest.getHeader("userInfo");
        try {
            userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
        } catch (UnsupportedEncodingException e) {
            log.error("编码错误，e=" + e);
        }
        return Optional.ofNullable(userInfo)
                .map(val -> JacksonUtils.getJsonToBean(val, User.class)).map(UserConvertor.INSTANCE::toUserDto)
                .orElse(null);
    }

    @Deprecated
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

    protected String getLang() {
        String lang = httpRequest.getHeader("Accept-Language");
        if (CharSequenceUtil.isBlank(lang)) {
            lang = "cn";
        }
        return lang;
    }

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


//	private String getRequestToken(HttpServletRequest httpRequest) {
//		//从header中获取token
//		String token = httpRequest.getHeader("token");
//
//		//如果header中不存在token，则从参数中获取token
//		if (StringUtil.isBlank(token)) {
//			token = httpRequest.getParameter("token");
//		}
//		//用户分享生成的token只允许放在header中
//		if(StringUtil.isBlank(token)){
//			token = httpRequest.getHeader("sharedToken");
//		}
//		return token;
//	}
//
//	protected Long getUserId() {
//		return getUser().getUserId();
//	}
//
//	protected Integer getUserType() {
//		return getUser().getUserType();
//	}
//
//	/**
//	 * 校验用户是否有操作车辆的权限
//	 */
//	protected void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId) {
//		authService.authUserOperaCar(userType, userId, targetUserType, targetUserId);
//	}
//
//	/**
//	 * 校验用户是否是通过IMEI登录的用户，宜农科技下级，则没有权限
//	 */
//	protected void authUserOperaCarSpecific(UserDto user, CarDto carDB) {
//		authService.authUserOperaCarSpecific(user, carDB);
//	}
//
//	/**
//	 * 校验用户是否有操作车辆的权限  有返回值
//	 */
//	protected Boolean AuthUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId) {
//		return authService.AuthUserOperaCar(userType, userId, targetUserType, targetUserId);
//	}
//
//	/***
//	 * 校验用户是否有操作车辆的权限
//	 */
//	protected void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId, Long parentId) {
//		authService.authUserOperaCar(userType, userId, targetUserType, targetUserId, parentId);
//	}
//
//	/**
//	 * 检查是不是体验用户
//	 * @param user
//	 */
//	protected void demoCheck(UserDto user) {
//		userService.demoCheck(user);
//	}
//
	protected Long getCarId(Long carId, String imei){
		TokenUser userToken = getTokenUser();
		Long carId1;
		/** 判断是否单车用户 */
		if (UserConstant.USER_TYPE_CAR == userToken.getUserType()) {
			carId1 = userToken.getUserId();
		} else {
			if (carId == null && StringUtil.isEmpty(imei)) {
				throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
			} else if (carId == null && StringUtil.isNotEmpty(imei)) {
				CarDto car = carService.getBasebyImei(imei);
				if (Objects.isNull(car)) {
					throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
				}
				carId1 = car.getCarId();
			} else {
				carId1 = carId;
			}
		}
		return carId1;
	}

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
//			LogUtil.error("用户{}对目标用户{}进行操作被拦截", userId, targetUserId);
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
//			LogUtil.error("用户{}对目标用户{}进行操作被拦截，原因：目标用户类型不属于车辆用户", userId, targetUserId);
//			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//		}
//		Boolean boundFlag = toClientUserCarBoundService.authUserCarBound(userId, targetUserId);
//		if (!boundFlag) {
//			LogUtil.error("用户{}对目标设备{}进行操作被拦截，原因：目标设备不属于该用户", userId, targetUserId);
//			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//		}
//	}
}
