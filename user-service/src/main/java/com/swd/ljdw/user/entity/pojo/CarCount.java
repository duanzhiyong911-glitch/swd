package com.swd.ljdw.user.entity.pojo;

import lombok.Data;

/**
 * @author zcone
 */
@Data
public class CarCount {

    /** 用户id */
    private Long userId;

    private Long carId;

    /** 添加时间 */
    private String joinTime;
    /** 激活时间 */
    private String activeTime;

    /**
     * 操作人员id
     */
    private Long operaUserId;

    private String parentLink;

}
