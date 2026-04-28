package com.swd.ljdw.user.service.impl;  
  
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.UserFic;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.TokenService;
import com.swd.ljdw.user.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service("tokenService")  
public class TokenServiceImpl implements TokenService {  
	@Autowired  
    private RedisService redisService;

	@Override
	public void setUser(String token, User user) {
		String id = RedisConstant.REDIS_TOKEN_USER + user.getUserId();
		String userFicTokenId = null;

		//虚拟用户登录
		if (user.getUserFic() != null) {
			//例子: user.1.userfic , 比实体用户多一个 _userfic. + 虚拟用户编号
			UserFic userFic = user.getUserFic();
			userFicTokenId = id + RedisConstant.REDIS_APPEND_USERFIC + user.getUserFic().getUserFicId();
			redisService.add(RedisConstant.REDIS_TOKEN_USERFIC + userFic.getUserFicId(), JSON.toJSONString(userFic), RedisConstant.REDIS_TOKEN_SEC);
			user.setUserFic(null);
		}else if ((UserConstant.ACCOUNT_CAR).equals(user.getUserType())) {
			//imei登录
			id = RedisConstant.REDIS_TOKEN_CAR + user.getUserId();
		}

		redisService.add(id, JSON.toJSONString(user), RedisConstant.REDIS_TOKEN_SEC);
		redisService.add(RedisConstant.REDIS_TOKEN_LANG_PREFIX + token, user.getLang(), RedisConstant.REDIS_TOKEN_SEC);
		String tokenId = userFicTokenId == null ? id : userFicTokenId;
		if (StringUtil.isNotBlank(token)) {
			redisService.add(RedisConstant.REDIS_TOKEN + token, tokenId, RedisConstant.REDIS_TOKEN_SEC);
		}
	}

	@Override
	public void setUserV2(String token, TokenUser user) {
		String id = RedisConstant.REDIS_TOKEN_USER + user.getUserId();
		String userFicTokenId = null;
		 if (Objects.equals(UserConstant.USER_TYPE_CAR, user.getUserType())) {
			//imei登录
			id = RedisConstant.REDIS_TOKEN_CAR + user.getUserId();
		}
		redisService.add(id, JSON.toJSONString(user), RedisConstant.REDIS_TOKEN_SEC);
		redisService.add(RedisConstant.REDIS_TOKEN_LANG_PREFIX + token, user.getLang(), RedisConstant.REDIS_TOKEN_SEC);
		String tokenId = userFicTokenId == null ? id : userFicTokenId;
		if (StringUtil.isNotBlank(token)) {
			redisService.add(RedisConstant.REDIS_TOKEN + token, tokenId, RedisConstant.REDIS_TOKEN_SEC);
		}
	}

	@Override
	public void setUser(String token, User user, boolean autoLogin) {
		this.setUser(token, user);
		if (autoLogin) {
			redisService.add(RedisConstant.REDIS_AUTO_LOGIN_FLAG + token, RedisConstant.REDIS_AUTO_LOGIN_FLAG, RedisConstant.REDIS_TOKEN_SEC);
		}
	}

	@Override
	public void setSharedUser(String token, User user, Integer expired){
		String id = RedisConstant.SHARE_TOKEN_USER + user.getUserId();
		redisService.add(id, JSON.toJSONString(user), expired);
		redisService.add(RedisConstant.SHARE_TOKEN + token, id, expired);
	}

	@Override
	public User getUser(String token) {

		String tokenId = redisService.get(RedisConstant.REDIS_TOKEN + token);
		if (StringUtil.isBlank(tokenId)) {
			return null;
		}

		UserFic userFic = null;
		//是否为虚拟用户
		if (tokenId.contains(RedisConstant.REDIS_APPEND_USERFIC)) {
			String [] key = tokenId.split("_");
			tokenId = key[0];
			String userFicStr = redisService.get(key[1]);
			if (StringUtil.isBlank(userFicStr)) {
				return null;
			}
			userFic = JSON.parseObject(userFicStr, UserFic.class);
		}

		String userStr = redisService.get(tokenId);
		if (StringUtil.isBlank(userStr)) {
			return null;
		}
		User user = JSON.parseObject(userStr, User.class);
		user.setUserFic(userFic);
		return user;
	}

	@Override
	public User getSharedUser(String token){
		String tokenId = redisService.get(RedisConstant.SHARE_TOKEN + token);
		if (StringUtil.isBlank(tokenId)) {
			return null;
		}
		String userStr = redisService.get(tokenId);
		if (StringUtil.isBlank(userStr)) {
			return null;
		}
		User user = JSON.parseObject(userStr, User.class);
		return user;
	}

	@Override
	public boolean getIsExistUser(String token) {

		String tokenId =redisService.get(RedisConstant.REDIS_TOKEN+token);
		if(StringUtil.isBlank(tokenId)) {
			return false;
		}

		String userStr = redisService.get(tokenId);
		if(StringUtil.isBlank(userStr)) {
			return false;
		}
		return true;
	}

	@Override
	public void clearTokenV1(String redisPrefix, Long id) {
		redisService.del(redisPrefix+id);
	}
	
	@Override
	public void clearToken(Integer userType,Long userId) {
		/**获取用户token列表*/
		String userKey=RedisConstant.REDIS_ACCOUNT_USER_TOKEN_LIST+userType+"."+userId;
		List<String> tokens=redisService.getList(userKey);
		for(String token:tokens){
			redisService.del(token);
		}
		redisService.del(userKey);
	}

	@Override
	public void clearToken(String token) {
		redisService.del(RedisConstant.REDIS_TOKEN + token);
	}

}  