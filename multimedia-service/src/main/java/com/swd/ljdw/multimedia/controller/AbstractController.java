package com.swd.ljdw.multimedia.controller;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.multimedia.entity.pojo.ToClientUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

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



}
