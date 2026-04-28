package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/21 16:42
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LastPosDto {

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "最后交互时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String dataDt;

    @ApiModelProperty(value = "定位时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String pointDt;

    @ApiModelProperty(value = "定位方式")
    private Integer pointType;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "海拔高度")
    private Integer altitude;

    @ApiModelProperty("静止时长")
    private String stopDt;

    @ApiModelProperty(value = "速度")
    private Integer speed;

    @ApiModelProperty(value = "方向")
    private Integer dir;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "告警")
    private String alarm;

    @ApiModelProperty(value = "扩展字段")
    private String exData;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "是否在线")
    private Integer online;

    @ApiModelProperty(value = "运动状态 1：静止、2：运动")
    private Integer runStatus;
}
