package com.swd.ljdw.alarm.controller;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.Preference;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.util.JacksonUtils;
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
	private RemoteUserPerfenceService userPerfenceService;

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
		user.setMileageUnit(Objects.isNull(user.getMileageUnit()) ? Preference.Mileage.DEFAULT_VALUE : user.getMileageUnit());	}

}
