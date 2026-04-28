package com.swd.ljdw.device.entity.dto;

import lombok.Data;

/**
 * @author admin
 */
@Data
public class CarPastDto {

    /** 用户id */
    private Long userId;
//    /** 父id */
//    private Long parentId;
//    /** 用户类型 */
//    private Integer userType;
//    /** 用户显示名称 */
//    private String name;
//
//    private String parentLink;
    private Integer platformCount;
    private Integer serviceCount;
}
