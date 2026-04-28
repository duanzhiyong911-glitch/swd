package com.swd.ljdw.user.entity.dto.mid;


import lombok.Data;

@Data
public class UserCount {


    /** 用户id */
    private Long userId;

    private Long carId;


    /** 服务时间 */
    private Integer serviceTimeCount;
    /** 用户类型 */
    private Integer userType;

    private String parentLink;

    private Integer serviceState;
}
