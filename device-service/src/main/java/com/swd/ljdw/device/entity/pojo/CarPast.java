package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class CarPast {

    /** 用户id */
    private Long userId;
    /** 父id */
    private Long parentId;
    /** 用户类型 */
    private Integer userType;
    /** 用户显示名称 */
    private String name;

    private Date activeTime;

    private String parentLink;
    private Integer platformCount;
    private Integer serviceCount;
}
