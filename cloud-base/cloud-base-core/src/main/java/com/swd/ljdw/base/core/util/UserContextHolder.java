package com.swd.ljdw.base.core.util;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.extern.slf4j.Slf4j;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Optional;

/**
 * 基于ThreadLocal存储当前登录用户信息
 *
 * @author huangjd
 * @date 2024/7/16 14:40
 */
@Slf4j
public class UserContextHolder {
    private static final ThreadLocal<TokenUser> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(TokenUser user) {
        currentUser.set(user);
    }

    public static Optional<TokenUser> getCurrentUser() {
        return Optional.ofNullable(currentUser.get());
    }

    public static void clearCurrentUser() {
        currentUser.remove();
    }

    /**
     * string userinfo 转换成 TokenUser
     *
     * @return
     */
    public static TokenUser parseTokenUserFromUserInfo(String userInfo) {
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
