package com.swd.ljdw.general.entity.dto.feign;

import lombok.Data;

import java.util.List;


@Data
public class SpeedingDetailsExportDto {

    /**
     * 车辆id
     */
    private List<Long> carIds;
    /**
     * 车辆id
     */
    private Long carId;
    /**
     * 超速开始时间
     */
    private String startTime;

    /**
     * 超速结束时间
     */
    private String endTime;
}
