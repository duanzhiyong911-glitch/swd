package com.swd.ljdw.user.entity.pojo;

import cn.hutool.core.date.DateTime;
import lombok.Data;

/**
 * @author admin
 */
@Data
public class Invitation {
    /**
     * id
     */
    private Integer id;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 用户类型
     */
    private Integer userType;

    /**
     * 邀请码
     */
    private String invitationCode;

    /**
     * 创建时间
     */
    private DateTime createTime;

    /**
     * 更新时间
     */
    private DateTime updateTime;
}
