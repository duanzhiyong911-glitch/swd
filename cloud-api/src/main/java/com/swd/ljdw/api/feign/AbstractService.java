package com.swd.ljdw.api.feign;

import cn.hutool.core.util.CharsetUtil;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.util.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Optional;

/**
 * Controller公共组件
 *
 * @author saiuna
 */
@Slf4j
public abstract class AbstractService {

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
}
