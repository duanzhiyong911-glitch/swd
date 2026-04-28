package com.swd.ljdw.device.entity.pojo.vo;


import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CarFrontierApiVo {


    /**
     * startTime 轨迹开始时间
     */
    private String startTime;

    /**
     * endTime 轨迹结束时间
     */
    private String endTime;

}
