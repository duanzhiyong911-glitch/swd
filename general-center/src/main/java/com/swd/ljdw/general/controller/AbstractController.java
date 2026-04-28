package com.swd.ljdw.general.controller;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.Preference;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.general.util.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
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
	private HttpServletRequest httpRequest;

	@Value("${spring.profiles.active}")
	private String environment;
	
	@Autowired
	private RemoteUserPerfenceService userPerfenceService;

	/**
	 * @deprecated use {@link AbstractController#getTokenUser()}
	 */
	@Deprecated
	protected User getUser() {
		String userInfo = httpRequest.getHeader("userInfo");
		if (userInfo == null) {
			TokenUser tokenUser = (TokenUser) httpRequest.getAttribute("userInfo");
			if (tokenUser == null) {
				return null;
			}
			return BeanUtil.copyToEntity(tokenUser, User.class);
		}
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
		if (userInfo == null) {
			return (TokenUser) httpRequest.getAttribute("userInfo");
		}
		try {
			userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
		} catch (UnsupportedEncodingException e) {
			log.error("编码错误，e=" + e);
		}
		return Optional.ofNullable(userInfo)
				.map(val -> JSON.parseObject(val, TokenUser.class))
				.orElse(null);
	}

	protected String getLang() {
		ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		String lang = "";
		if (Objects.nonNull(servletRequestAttributes)) {
			lang = servletRequestAttributes.getRequest().getHeader("Accept-Language");
			if (CharSequenceUtil.isBlank(lang)) {
				lang = Objects.equals(SysConstant.PROFILE_ABROAD, environment) ? "en" : "cn";
			}
		}
		return lang;
	}

	protected void isAdmin() {
		User userToken = getUser();
		if (!UserConstant.ACCOUNT_ADMIN.equals(userToken.getUserType())) {
			throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
		}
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
}
