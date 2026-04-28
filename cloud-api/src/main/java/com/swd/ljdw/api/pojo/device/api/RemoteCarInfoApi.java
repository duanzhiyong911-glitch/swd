package com.swd.ljdw.api.pojo.device.api;

import lombok.Data;

@Data
public class RemoteCarInfoApi {

    /** carNo */
    private String carNo;
    /** 经度 */
    private Double lon;
    /** 纬度 */
    private Double lat;
    /** 经度 */
    private Double lonc;
    /** 纬度 */
    private Double latc;

    /** 定位时间 */
    private String pointDt;


}
