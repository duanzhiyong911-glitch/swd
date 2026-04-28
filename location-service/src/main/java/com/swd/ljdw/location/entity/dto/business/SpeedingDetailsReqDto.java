package com.swd.ljdw.location.entity.dto.business;

import lombok.Data;

@Data
public class SpeedingDetailsReqDto {
    /**
     * 组织id
     */
    private Long entId;
    /**
     * 车辆id
     */
    private Long carId;

    /**
     * 超速持续时间
     */
    private Long duration;

    /**
     * 超速开始时间
     */
    private String startTime;

    /**
     * 超速结束时间
     */
    private String endTime;

    /**
     * 车辆分组id
     */
    private Integer carGroupId;

    /**
     * 分页索引
     */
    private Integer pageIndex;

    /**
     * 分页大小
     */
    private Integer pageSize;

    private Integer mapType;
}
