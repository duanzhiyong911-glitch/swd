package com.swd.ljdw.api.pojo.device;

import lombok.Data;

@Data
public class RemoteFleetCarSta {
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
