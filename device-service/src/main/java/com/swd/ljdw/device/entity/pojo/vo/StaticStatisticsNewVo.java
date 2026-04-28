package com.swd.ljdw.device.entity.pojo.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * 静止统计新返回实体
 * @author xJh
 * @date 2025/8/29
 **/
@Data
@RequiredArgsConstructor
public class StaticStatisticsNewVo {
    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "carId")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty(value = "entId")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    @ApiModelProperty(value = "归属客户名称")
    private String parentName;

    //UTC0
    @ApiModelProperty(value = "静止开始时长")
    private String staticStartTime;

    @ApiModelProperty(value = "静止时长时间戳")
    private Long staticTime;

    @ApiModelProperty(value = "静止时长")
    private String staticDuration;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

}
