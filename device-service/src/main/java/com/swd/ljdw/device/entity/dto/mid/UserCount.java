package com.swd.ljdw.device.entity.dto.mid;


import lombok.Data;

import java.util.Date;

@Data
public class UserCount {

    /**
     * 组织id
     */
    private Long entId;
    /**
     * 部门id
     */
    private Long deptId;
    /**
     * 设备id
     */
    private Long carId;

    /** 服务时间 */
    private Integer serviceTimeCount;
    /** 用户类型 */
    private Integer userType;
    /**
     * 服务状态
     */
    private Integer serviceState;
    /**
     * 加入时间
     */
    private Date joinTime;
    /**
     * 激活时间
     */
    private Date activeTime;
}
