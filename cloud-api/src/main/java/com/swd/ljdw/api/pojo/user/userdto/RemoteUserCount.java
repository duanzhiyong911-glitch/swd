package com.swd.ljdw.api.pojo.user.userdto;


import lombok.Data;

@Data
public class RemoteUserCount {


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
