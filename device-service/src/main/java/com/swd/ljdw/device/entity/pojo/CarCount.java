package com.swd.ljdw.device.entity.pojo;


import lombok.Data;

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
