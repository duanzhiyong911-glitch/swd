package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.user.mapper.core.AutoLoginUserMenuDao;
import com.swd.ljdw.user.service.AutoLoginUserService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
public class AutoLoginUserServiceImpl implements AutoLoginUserService {

    @Autowired
    private AutoLoginUserMenuDao autoLoginUserMenuDao;

    @Autowired
    private RedisService redisService;

    @Override
    public List<Long> findMenuIdByUserId(Long userId) {
        if (Objects.isNull(userId)) {
            return Collections.emptyList();
        }
        return autoLoginUserMenuDao.queryMenuIdByUserId(userId);
    }

    @Override
    public Boolean validAutoLoginUser(String token) {
        if (StringUtil.isBlank(token)) {
            return false;
        }
        return RedisConstant.REDIS_AUTO_LOGIN_FLAG.equals(redisService.get(RedisConstant.REDIS_AUTO_LOGIN_FLAG + token));
    }
    @Override
    public void setAutoLoginParentUser(String userId, String parentUserId){
        redisService.set(RedisConstant.REDIS_AUTO_LOGIN_USER_REL,userId,parentUserId);
    }
    @Override
    public String getAutoLoginParentUserId(String userId){
       return redisService.get(RedisConstant.REDIS_AUTO_LOGIN_USER_REL,userId);
    }

}
