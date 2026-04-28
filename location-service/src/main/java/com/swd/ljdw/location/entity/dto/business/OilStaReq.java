package com.swd.ljdw.location.entity.dto.business;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class OilStaReq implements Serializable {
    private static final long serialVersionUID = 1831680235545254026L;
    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
    @ApiModelProperty(value = "speed")
    private Integer speed;
    /***/
    @ApiModelProperty(value = "seconds")
    private Integer seconds;

    /**油量变化阈值*/
    @ApiModelProperty(value = "油量变化阈值")
    private Integer threshold;

    @ApiModelProperty(value = "是否过滤")
    private Boolean filter;
    
    @ApiModelProperty(value = "是否去重")
    private Boolean filterRepeat;
    
    /**时间间隔 s*/
    @ApiModelProperty(value = "时间间隔(s)")
    private Long interval;

    @ApiModelProperty(value = "时区偏移(s)")
    private Integer timeZoneSecond;

    /**加油速率*/
    @ApiModelProperty(value = "最小加油速率(L/s)")
    private Double minRate;

    /**加油速率*/
    @ApiModelProperty(value = "最大加油速率(L/s)")
    private Double maxRate;

    /**油量变化时长， 秒数*/
    @ApiModelProperty(value = "油量变化时长(秒)")
    private Long changeSecondTime;

    /**
     * 导出任务id
     */
    @ApiModelProperty(value = "导出任务id")
    private Long taskId;
}
