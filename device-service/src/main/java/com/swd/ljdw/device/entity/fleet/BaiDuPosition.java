package com.swd.ljdw.device.entity.fleet;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BaiDuPosition {
    private Long id;

    private String imeiStartEndTime;

    private Integer mileage;

    private String startTime;

    private String updateTime;
}
