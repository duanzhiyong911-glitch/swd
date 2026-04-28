package com.swd.ljdw.api.pojo.device.api;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName : CarStatusLocationInfo
 * @Description :
 * @Author : huangzhaokun
 * @Date: 2023/11/20  15:05
 */
@Data
public class CarStatusLocationInfo {


    /**
     * 距离中心点距离
     */
    @ApiModelProperty("距离中心点距离")
    private double distance = 0 ;

    /**
     * 点位显示状态：0.不显示 1.显示
     */
    @ApiModelProperty("点位显示状态：0.不显示 1.显示")
    private String show = "0";

    /** 经度 */
    @ApiModelProperty("经度")
    private Double lon;
    /** 纬度 */
    @ApiModelProperty("纬度")
    private Double lat;
}
