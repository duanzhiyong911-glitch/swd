package com.swd.ljdw.user.service;

import java.util.List;

public interface AutoLoginUserService {

    /**
     * 查询免登录用户需要显示的菜单id
     * @param userId    用户id
     * @return  菜单id
     */
    List<Long> findMenuIdByUserId(Long userId);

    /**
     * 判断token对应的用户是否为免登录用户
     * @param token 用户token
     * @return  TRUE or FALSE
     */
    Boolean validAutoLoginUser(String token);

    void setAutoLoginParentUser(String userId, String parentUserId);

    String getAutoLoginParentUserId(String userId);
}
