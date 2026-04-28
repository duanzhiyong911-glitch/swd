package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.Invitation;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * @author admin
 */
@Repository
public interface InviteDao {
    /**
     * 获取邀请码
     * @param userId 用户id
     * @return 邀请码
     */
    String getInvitationCode(@Param("userId") Long userId);

    /**
     * 插入
     * @param invitation 邀请实体
     * @return 插入成功数
     */
    int insert(Invitation invitation);

    /**
     * 根据邀请码获取所属用户Id
     * @param invitationCode 邀请码
     * @return 上级用户Id
     */
    Long getUserId(@Param("invitationCode") String invitationCode);
}
