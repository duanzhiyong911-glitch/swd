package com.swd.ljdw.device.entity.pojo.openApi;

import lombok.Data;

@Data
public class CarInfoApi {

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
