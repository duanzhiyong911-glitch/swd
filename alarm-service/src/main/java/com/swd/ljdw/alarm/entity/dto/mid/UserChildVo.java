package com.swd.ljdw.alarm.entity.dto.mid;

import java.io.Serializable;

/**
 * 用户
 * @author LiuYadai 2023年1月12日11:54:53
 */
public class UserChildVo implements Serializable {

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 下级用户id（含非直属下级）
     */
    private Long childId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getChildId() {
        return childId;
    }

    public void setChildId(Long childId) {
        this.childId = childId;
    }

    @Override
    public String toString() {
        return "UserParentLinkVo{" +
                "userId=" + userId +
                ", childId=" + childId +
                '}';
    }
}
