package com.swd.ljdw.user.service;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.user.entity.pojo.User;

import java.util.Set;

/**
 * shiro相关接口
 *
 * @author Mark sunlightcs@gmail.com
 */
public interface ShiroService {
    /**
     * 获取用户权限列表
     */
    Set<String> getUserPermissions(User user);

    User queryByToken(String token);

    /**
     * 根据用户ID，查询用户
     * @param userId
     */
    User queryUser(Long userId);

//    /**
//     * 根据商业模式（B端/C端）获取用户信息
//     * @param bizModel 商业模式
//     * @return JSONObject
//     */
//    JSONObject getUserByBizModel(String bizModel);

//    /**
//     * 获取B端用户
//     * @return User
//     */
//    User getToBizUser();
}
