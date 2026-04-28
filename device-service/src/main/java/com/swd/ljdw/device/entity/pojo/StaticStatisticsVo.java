package com.swd.ljdw.device.entity.pojo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

@Data
public class StaticStatisticsVo implements Comparable<StaticStatisticsVo>{

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "设备类型")
    private Integer machineType;

    @ApiModelProperty(value = "carId")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty(value = "归属客户名称")
    private String parentName;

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

    @ApiModelProperty(value = "速度")
    private Integer speed;

    @ApiModelProperty(value = "acc状态")
    private Integer accStatus;

    @ApiModelProperty(value = "acc时间")
    private long accTime;

    @ApiModelProperty(value = "扩展字段")
    private String exData;

    @ApiModelProperty(value = "激活时间")
    private String activeTime;
    @ApiModelProperty(value = "是否在线")
    private Integer online;
    @ApiModelProperty(value = "心跳时间")
    private Long heartTime;
    @ApiModelProperty(value = "用户uid")
    private Long userId;
    @ApiModelProperty(value = "组织名称")
    private String name;
    @ApiModelProperty(value = "组织ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    @Override
    public int compareTo(@NotNull StaticStatisticsVo o) {
        return this.getStaticStartTime().compareTo(o.getStaticStartTime());
    }

}
