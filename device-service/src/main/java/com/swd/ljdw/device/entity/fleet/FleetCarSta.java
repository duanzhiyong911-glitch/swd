package com.swd.ljdw.device.entity.fleet;

import lombok.Data;

@Data
public class FleetCarSta {
    /**
     * 车辆id
     */
    private Long carId;
    /**
     * 时间
     */
    private String dataDt;
    private Double lat;
    private Double lon;
    private String pointDt;

}
