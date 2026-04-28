package com.swd.ljdw.user.service;


import com.swd.ljdw.user.entity.pojo.phone.vo.FriendsJPushVO;

/**
 * 好友关联极光推送
 * @author ZhangQin
 */
public interface JiGuangService {

    /**
     * 邀请好友
     * @param friendsJPushVO
     */
    void invite(FriendsJPushVO friendsJPushVO);

    /**
     * 同意好友申请

     */
    void accept(FriendsJPushVO friendsJPushVO);

    /**
     * 解除好友绑定

     */
    void release(FriendsJPushVO friendsJPushVO);
}
