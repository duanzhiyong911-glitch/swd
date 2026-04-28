package com.swd.ljdw.user.service.elhalcon;

import com.swd.ljdw.user.entity.pojo.User;

/**
 * @author admin
 */
public interface CustomService {
    /**
     * 获取邀请码
     * @param user 用户Id
     * @return 邀请码
     * @throws InterruptedException
     */
    String getInvitationCode(User user);

    /**
     * 根据邀请码获取上级用户Id
     * @param invitationCode 邀请码
     * @return 上级用户id
     */
    Long getUserId(String invitationCode);
}
