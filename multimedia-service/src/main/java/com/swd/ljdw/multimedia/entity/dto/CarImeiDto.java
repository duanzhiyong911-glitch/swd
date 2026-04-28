package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

@Data
public class CarImeiDto {
    /**
     * 车辆id
     */
    private Long carId;
    /**
     * imei
     */
    private String imei;

    private Integer machineType;
}
