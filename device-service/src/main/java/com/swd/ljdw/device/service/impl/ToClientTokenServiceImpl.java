package com.swd.ljdw.device.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.ToClientTokenService;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
public class ToClientTokenServiceImpl implements ToClientTokenService {
	@Autowired  
    private RedisService redisService;

	@Autowired
	private RemoteAppPushService remoteAppPushService;

	@Override
	public void setToClientUser(String token, ToClientUser toClientUser) {
		String tokenId = RedisConstant.REDIS_TOKEN_CLIENT_USER + toClientUser.getUserId();
		if (UserConstant.ACCOUNT_CAR.equals(toClientUser.getUserType())) {
			// imei登录
			tokenId = RedisConstant.REDIS_TOKEN_CAR + toClientUser.getUserId();
		}
		// 判断是否是手机定位用户
		if (UserConstant.ACCOUNT_CLIENT_USER.equals(toClientUser.getUserType())) {
			// 删除推送信息
			remoteAppPushService.delByIdAndType(toClientUser.getUserId(),toClientUser.getUserType());
			// 获取旧token
			String oldUserInfo = redisService.get(RedisConstant.REDIS_TOKEN_CLIENT_USER+toClientUser.getUserId());
			ToClientUser clientUser = JSON.parseObject(oldUserInfo, ToClientUser.class);
			if (!Objects.isNull(clientUser)){
				String oldToken = clientUser.getToken();
				boolean checkContain = redisService.containToSet(RedisConstant.REDIS_CLIENT_INVALID_TOKEN + toClientUser.getUserId(), oldToken);
				if (!StringUtil.isEmpty(oldToken) && !checkContain){
					// 保存失效token
					redisService.addToSet(RedisConstant.REDIS_CLIENT_INVALID_TOKEN + toClientUser.getUserId(),oldToken);
					// 设置过期时间
					redisService.expire(RedisConstant.REDIS_CLIENT_INVALID_TOKEN + toClientUser.getUserId(),RedisConstant.REDIS_TOKEN_SEC, TimeUnit.SECONDS);
				}
			}
			// 更新最近上线时间
			String userId = String.valueOf(toClientUser.getUserId());
			if (StrUtil.isNotEmpty(userId)){
				redisService.add(RedisConstant.LAST_LOGIN_TIME+":"+userId,String.valueOf(DateUtil.current()));
			}
		}
		//添加token对应的语言
		redisService.add(RedisConstant.REDIS_TOKEN_LANG_PREFIX + token, toClientUser.getLang(), RedisConstant.REDIS_TOKEN_SEC);
		redisService.add(tokenId, JSON.toJSONString(toClientUser), RedisConstant.REDIS_TOKEN_SEC);
		if (StringUtil.isNotBlank(token)) {
			redisService.add(RedisConstant.REDIS_TOKEN + token, tokenId, RedisConstant.REDIS_TOKEN_SEC);
		}
	}

	@Override
	public void setSharedUser(String token, User user, Integer expired){
		String id = RedisConstant.SHARE_TOKEN_USER + user.getUserId();
		redisService.add(id, JSON.toJSONString(user), expired);
		redisService.add(RedisConstant.SHARE_TOKEN + token, id, expired);
	}

	@Override
	public ToClientUser getToClientUser(String token) {
		String tokenId = redisService.get(RedisConstant.REDIS_TOKEN + token);
		if (StringUtil.isBlank(tokenId)) {
			return null;
		}
		String userStr = redisService.get(tokenId);
		if (StringUtil.isBlank(userStr)) {
			return null;
		}
		return JSON.parseObject(userStr, ToClientUser.class);
	}

	@Override
	public ToClientUser getToClientUser(Long userId){
		String userStr = redisService.get(RedisConstant.REDIS_TOKEN_CLIENT_USER + userId);
		if (StringUtil.isBlank(userStr)) {
			return null;
		}
		return JSON.parseObject(userStr, ToClientUser.class);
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

	@Override
	public void clearToken(ToClientUser tokenUser) {
		Long userId = tokenUser.getUserId();
		String token = tokenUser.getToken();
		// 删除失效token
		redisService.del(RedisConstant.REDIS_CLIENT_INVALID_TOKEN + userId);
		redisService.del(RedisConstant.REDIS_TOKEN + token);
	}


}  